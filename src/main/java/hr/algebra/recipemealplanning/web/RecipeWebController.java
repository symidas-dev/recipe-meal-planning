package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.MethodSuggestion;
import hr.algebra.recipemealplanning.ai.RecipeMethodPort;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.exception.CircularDependencyException;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.dto.ScaledRecipeDTO;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class RecipeWebController {

    private static final Logger log = LoggerFactory.getLogger(RecipeWebController.class);

    private final RecipeService recipeService;
    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final MarkdownRenderer markdownRenderer;
    private final RecipeMethodPort recipeMethodPort;
    private final boolean aiEnabled;

    public RecipeWebController(
            RecipeService recipeService,
            TheoreticalIngredientRepository theoreticalIngredientRepository,
            MarkdownRenderer markdownRenderer,
            RecipeMethodPort recipeMethodPort,
            @Value("${app.ai.enabled:true}") boolean aiEnabled) {
        this.recipeService = Objects.requireNonNull(recipeService, "recipeService must not be null");
        this.theoreticalIngredientRepository = Objects.requireNonNull(theoreticalIngredientRepository, "theoreticalIngredientRepository must not be null");
        this.markdownRenderer = Objects.requireNonNull(markdownRenderer, "markdownRenderer must not be null");
        this.recipeMethodPort = Objects.requireNonNull(recipeMethodPort, "recipeMethodPort must not be null");
        this.aiEnabled = aiEnabled;
    }

    @ModelAttribute("aiEnabled")
    public boolean aiEnabled() {
        return aiEnabled;
    }

    @ModelAttribute("activeNav")
    public String activeNav() {
        return "recipes";
    }
    @ModelAttribute("measurementUnits")
    public hr.algebra.recipemealplanning.domain.enums.MeasurementUnit[] measurementUnits() {
        return hr.algebra.recipemealplanning.domain.enums.MeasurementUnit.values();
    }


    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/recipes";
    }

    @GetMapping("/recipes")
    public String listRecipes(
            @RequestParam(name = "maxCalories", required = false) BigDecimal maxCalories,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "12") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<RecipeResponseDTO> recipesPage = maxCalories != null && maxCalories.compareTo(BigDecimal.ZERO) > 0
                ? recipeService.listActiveCookbookUnderCalories(maxCalories, pageable)
                : recipeService.listActiveCookbook(pageable);

        model.addAttribute("recipesPage", recipesPage);
        model.addAttribute("recipes", recipesPage.getContent());
        model.addAttribute("maxCalories", maxCalories);
        return "recipes/list";
    }

    @GetMapping("/recipes/{id}")
    public String showRecipeTechnicalSheet(
            @PathVariable("id") Long id,
            @RequestParam(name = "servings", required = false) Integer servings,
            Model model) {

        RecipeResponseDTO recipe = recipeService.getRecipeTechnicalSheet(id);
        int effectiveServings = (servings != null && servings > 0) ? servings : recipe.referenceServings();

        if (effectiveServings != recipe.referenceServings()) {
            ScaledRecipeDTO scaledRecipe = recipeService.scaleRecipeForHeadcount(id, effectiveServings);
            model.addAttribute("scaledRecipe", scaledRecipe);
        }

        model.addAttribute("recipe", recipe);
        model.addAttribute("instructionsHtml", markdownRenderer.render(recipe.instructions()));
        model.addAttribute("servings", effectiveServings);
        return "recipes/detail";
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @GetMapping("/recipes/new")
    public String newRecipeForm(Model model) {
        if (!model.containsAttribute("recipeForm")) {
            model.addAttribute("recipeForm", new RecipeWebForm());
        }
        populateFormCatalogs(model);
        return "recipes/form";
    }
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @GetMapping("/recipes/{id}/edit")
    public String editRecipeForm(@PathVariable("id") Long id, Model model) {
        RecipeResponseDTO recipe = recipeService.getRecipeTechnicalSheet(id);
        RecipeWebForm form = new RecipeWebForm();
        form.setId(recipe.id());
        form.setTitle(recipe.title());
        form.setInstructions(recipe.instructions());
        form.setReferenceServings(recipe.referenceServings());
        form.setPrepTimeMinutes(recipe.prepTimeMinutes());
        form.setCookTimeMinutes(recipe.cookTimeMinutes());

        List<RecipeWebForm.RecipeItemWebForm> formItems = new ArrayList<>();
        for (var ingredient : recipe.ingredients()) {
            RecipeWebForm.RecipeItemWebForm item = new RecipeWebForm.RecipeItemWebForm();
            item.setTheoreticalIngredientId(ingredient.theoreticalIngredientId());
            item.setSubRecipeId(ingredient.subRecipeId());
            item.setDisplayAmount(ingredient.displayAmount());
            item.setDisplayUnit(ingredient.displayUnit());
            formItems.add(item);
        }
        form.setItems(formItems);

        model.addAttribute("recipeForm", form);
        model.addAttribute("isEdit", true);
        model.addAttribute("recipeId", id);
        populateFormCatalogs(model);
        return "recipes/form";
    }


    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/recipes")
    public String createRecipe(
            @Valid @ModelAttribute("recipeForm") RecipeWebForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            populateFormCatalogs(model);
            return "recipes/form";
        }

        try {
            List<RecipeItemCommand> commandItems = new ArrayList<>();
            for (RecipeWebForm.RecipeItemWebForm item : form.getItems()) {
                if (item.getTheoreticalIngredientId() != null) {
                    commandItems.add(RecipeItemCommand.ofCanonical(
                            item.getTheoreticalIngredientId(),
                            item.getDisplayAmount(),
                            item.getDisplayUnit()
                    ));
                } else if (item.getSubRecipeId() != null) {
                    commandItems.add(RecipeItemCommand.ofSubRecipe(
                            item.getSubRecipeId(),
                            item.getDisplayAmount(),
                            item.getDisplayUnit()
                    ));
                } else {
                    bindingResult.reject("item.missingTarget", "Each ingredient row must select an ingredient or a sub-recipe");
                    populateFormCatalogs(model);
                    return "recipes/form";
                }
            }

            RecipeCreateCommand command = new RecipeCreateCommand(
                    form.getTitle(),
                    form.getInstructions(),
                    form.getReferenceServings(),
                    form.getPrepTimeMinutes(),
                    form.getCookTimeMinutes(),
                    commandItems
            );

            RecipeResponseDTO created = recipeService.registerNewRecipe(command);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe '" + created.title() + "' registered successfully.");
            return "redirect:/recipes/" + created.id();

        } catch (CircularDependencyException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormCatalogs(model);
            return "recipes/form";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormCatalogs(model);
            return "recipes/form";
        }
    }
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/recipes/{id}")
    public String updateRecipe(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("recipeForm") RecipeWebForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("recipeId", id);
            populateFormCatalogs(model);
            return "recipes/form";
        }

        try {
            List<RecipeItemCommand> commandItems = new ArrayList<>();
            for (RecipeWebForm.RecipeItemWebForm item : form.getItems()) {
                if (item.getTheoreticalIngredientId() != null) {
                    commandItems.add(RecipeItemCommand.ofCanonical(
                            item.getTheoreticalIngredientId(),
                            item.getDisplayAmount(),
                            item.getDisplayUnit()
                    ));
                } else if (item.getSubRecipeId() != null) {
                    commandItems.add(RecipeItemCommand.ofSubRecipe(
                            item.getSubRecipeId(),
                            item.getDisplayAmount(),
                            item.getDisplayUnit()
                    ));
                } else {
                    bindingResult.reject("item.missingTarget", "Each ingredient row must select an ingredient or a sub-recipe");
                    model.addAttribute("isEdit", true);
                    model.addAttribute("recipeId", id);
                    populateFormCatalogs(model);
                    return "recipes/form";
                }
            }

            RecipeCreateCommand command = new RecipeCreateCommand(
                    form.getTitle(),
                    form.getInstructions(),
                    form.getReferenceServings(),
                    form.getPrepTimeMinutes(),
                    form.getCookTimeMinutes(),
                    commandItems
            );

            RecipeResponseDTO updated = recipeService.updateRecipe(id, command);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe '" + updated.title() + "' updated successfully.");
            return "redirect:/recipes/" + updated.id();

        } catch (CircularDependencyException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("recipeId", id);
            populateFormCatalogs(model);
            return "recipes/form";
        }
    }


    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/recipes/{id}/archive")
    public String archiveRecipe(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        recipeService.archiveRecipeFromCookbook(id);
        redirectAttributes.addFlashAttribute("successMessage", "Recipe archived from active cookbook.");
        return "redirect:/recipes";
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/recipes/ai/method")
    public ResponseEntity<Map<String, Object>> suggestMethod(@ModelAttribute("recipeForm") RecipeWebForm form) {
        if (!aiEnabled) {
            return aiError(HttpStatus.SERVICE_UNAVAILABLE, "The AI assistant is disabled.");
        }
        String title = form.getTitle() == null ? "" : form.getTitle().strip();
        if (title.isEmpty()) {
            return aiError(HttpStatus.BAD_REQUEST, "Add a recipe title before asking the assistant.");
        }
        List<String> ingredientLines = ingredientLines(form);
        if (ingredientLines.isEmpty()) {
            return aiError(HttpStatus.BAD_REQUEST, "Add at least one ingredient before asking the assistant.");
        }
        Integer requestedServings = form.getReferenceServings();
        int servings = requestedServings != null && requestedServings >= 1 ? requestedServings : 4;

        try {
            MethodSuggestion suggestion = recipeMethodPort.suggest(
                    title, servings, ingredientLines, form.getInstructions());
            return ResponseEntity.ok(Map.of(
                    "steps", suggestion.steps(),
                    "prepMinutes", suggestion.prepMinutes(),
                    "cookMinutes", suggestion.cookMinutes()));
        } catch (RuntimeException ex) {
            log.warn("AI method draft failed: {}", ex.toString());
            return aiError(HttpStatus.BAD_GATEWAY, "The AI bridge could not draft the method. Try again.");
        }
    }

    private static ResponseEntity<Map<String, Object>> aiError(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    private List<String> ingredientLines(RecipeWebForm form) {
        List<RecipeWebForm.RecipeItemWebForm> rows = form.getItems().stream()
                .filter(item -> item.getTheoreticalIngredientId() != null && item.getDisplayAmount() != null)
                .toList();
        if (rows.isEmpty()) {
            return List.of();
        }

        Set<Long> ids = rows.stream()
                .map(RecipeWebForm.RecipeItemWebForm::getTheoreticalIngredientId)
                .collect(Collectors.toSet());
        Map<Long, String> names = new HashMap<>();
        for (TheoreticalIngredient ingredient : theoreticalIngredientRepository.findAllById(ids)) {
            names.put(ingredient.getId(), ingredient.getDisplayName());
        }

        List<String> lines = new ArrayList<>();
        for (RecipeWebForm.RecipeItemWebForm row : rows) {
            String name = names.get(row.getTheoreticalIngredientId());
            if (name == null || name.isBlank()) {
                continue;
            }
            MeasurementUnit unit = row.getDisplayUnit() == null ? MeasurementUnit.GRAM : row.getDisplayUnit();
            lines.add(row.getDisplayAmount().stripTrailingZeros().toPlainString() + " " + unit.name() + " " + name);
        }
        return lines;
    }

    private void populateFormCatalogs(Model model) {
        List<TheoreticalIngredient> ingredients = theoreticalIngredientRepository.findAll();
        List<RecipeResponseDTO> subRecipes = recipeService.listActiveCookbook(PageRequest.of(0, 100)).getContent();
        model.addAttribute("availableIngredients", ingredients);
        model.addAttribute("canonicalIngredients", ingredients);
        model.addAttribute("availableSubRecipes", subRecipes);
    }
}
