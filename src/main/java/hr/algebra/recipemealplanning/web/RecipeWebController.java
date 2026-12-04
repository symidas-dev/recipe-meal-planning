package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.exception.CircularDependencyException;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.dto.ScaledRecipeDTO;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import java.util.List;
import java.util.Objects;

@Controller
public class RecipeWebController {

    private final RecipeService recipeService;
    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final MarkdownRenderer markdownRenderer;

    public RecipeWebController(
            RecipeService recipeService,
            TheoreticalIngredientRepository theoreticalIngredientRepository,
            MarkdownRenderer markdownRenderer) {
        this.recipeService = Objects.requireNonNull(recipeService, "recipeService must not be null");
        this.theoreticalIngredientRepository = Objects.requireNonNull(theoreticalIngredientRepository, "theoreticalIngredientRepository must not be null");
        this.markdownRenderer = Objects.requireNonNull(markdownRenderer, "markdownRenderer must not be null");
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
        Page<RecipeResponseDTO> recipesPage = recipeService.listActiveCookbook(pageable);

        List<RecipeResponseDTO> filteredRecipes;
        if (maxCalories != null && maxCalories.compareTo(BigDecimal.ZERO) > 0) {
            filteredRecipes = recipesPage.getContent().stream()
                    .filter(r -> r.nominalNutrition() != null &&
                            r.nominalNutrition().calories().compareTo(maxCalories) <= 0)
                    .toList();
        } else {
            filteredRecipes = recipesPage.getContent();
        }

        model.addAttribute("recipesPage", recipesPage);
        model.addAttribute("recipes", filteredRecipes);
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

    private void populateFormCatalogs(Model model) {
        List<TheoreticalIngredient> ingredients = theoreticalIngredientRepository.findAll();
        List<RecipeResponseDTO> subRecipes = recipeService.listActiveCookbook(PageRequest.of(0, 100)).getContent();
        model.addAttribute("availableIngredients", ingredients);
        model.addAttribute("canonicalIngredients", ingredients);
        model.addAttribute("availableSubRecipes", subRecipes);
    }
}
