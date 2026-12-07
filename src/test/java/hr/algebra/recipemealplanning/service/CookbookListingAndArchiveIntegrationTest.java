package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.TestcontainersConfiguration;
import hr.algebra.recipemealplanning.domain.entity.Recipe;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.repository.RecipeRepository;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@WithMockUser(username = "planner", roles = "PLANNER")
class CookbookListingAndArchiveIntegrationTest {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    private TheoreticalIngredient potato;

    @BeforeEach
    void setUp() {
        potato = theoreticalIngredientRepository.save(new TheoreticalIngredient(
                "Patata de Test", "en:test-potatoes", new BigDecimal("1.00"),
                new NutritionalInformation(
                        new BigDecimal("77.00"), new BigDecimal("2.00"), new BigDecimal("17.00"), new BigDecimal("0.10"))));
    }

    private RecipeResponseDTO register(String title, List<RecipeItemCommand> items) {
        return recipeService.registerNewRecipe(
                new RecipeCreateCommand(title, "Cocer y servir", 2, 5, 10, items));
    }

    private List<RecipeItemCommand> onePotatoLine() {
        return List.of(RecipeItemCommand.ofCanonical(potato.getId(), new BigDecimal("100.00"), MeasurementUnit.GRAM));
    }

    @Test
    @DisplayName("El recetario paginado devuelve las recetas activas con sus líneas de ingredientes resueltas")
    void shouldListActiveCookbookWithResolvedIngredients() {
        register("Puré de Test", onePotatoLine());

        Page<RecipeResponseDTO> page = recipeService.listActiveCookbook(
                PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "id")));

        RecipeResponseDTO listed = page.getContent().stream()
                .filter(dto -> dto.title().equals("Puré de Test"))
                .findFirst()
                .orElseThrow();
        assertThat(listed.ingredients()).hasSize(1);
        assertThat(listed.ingredients().getFirst().displayName()).contains("Patata de Test");
    }

    @Test
    @DisplayName("Archivar retira la receta del recetario pero la conserva resoluble para menús históricos")
    void shouldArchiveInsteadOfDeleting() {
        Long recipeId = register("Guiso Archivado", onePotatoLine()).id();

        recipeService.archiveRecipeFromCookbook(recipeId);

        assertThat(recipeService.listActiveCookbook(
                PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "id"))).getContent())
                .extracting(RecipeResponseDTO::id)
                .doesNotContain(recipeId);

        Recipe archived = recipeRepository.findById(recipeId).orElseThrow();
        assertThat(archived.isArchived()).isTrue();
        assertThat(archived.getIngredients()).hasSize(1);
    }

    @Test
    @DisplayName("Archivar una receta inexistente responde 404 en lugar de un 500")
    void shouldRejectArchivingUnknownRecipe() {
        assertThatThrownBy(() -> recipeService.archiveRecipeFromCookbook(999_999L))
                .isInstanceOf(hr.algebra.recipemealplanning.domain.exception.ResourceNotFoundException.class)
                .hasMessageContaining("999999");
    }

    @Test
    @DisplayName("El filtro por calorías solo devuelve recetas por debajo del umbral")
    void shouldFilterCookbookByCalorieCeiling() {
        register("Receta Ligera", onePotatoLine());

        Page<RecipeResponseDTO> under = recipeService.listActiveCookbookUnderCalories(
                new BigDecimal("100.00"), PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "id")));
        Page<RecipeResponseDTO> over = recipeService.listActiveCookbookUnderCalories(
                new BigDecimal("10.00"), PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "id")));

        assertThat(under.getContent()).extracting(RecipeResponseDTO::title).contains("Receta Ligera");
        assertThat(over.getContent()).extracting(RecipeResponseDTO::title).doesNotContain("Receta Ligera");
    }

    @Test
    @DisplayName("Las unidades contables no se convierten a gramos al registrar una receta")
    void shouldKeepCountUnitsLiteral() {
        RecipeResponseDTO created = recipeService.registerNewRecipe(
                new RecipeCreateCommand("Contables", "Cocer", 1, 0, 5,
                        List.of(RecipeItemCommand.ofCanonical(potato.getId(), new BigDecimal("3"), MeasurementUnit.UNIT))));

        assertThat(created.ingredients()).hasSize(1);
        assertThat(created.ingredients().getFirst().canonicalGrams()).isEqualByComparingTo(new BigDecimal("3"));
    }
}
