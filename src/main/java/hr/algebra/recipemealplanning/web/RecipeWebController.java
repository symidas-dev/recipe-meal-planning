package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.ai.MethodSuggestion;
import hr.algebra.recipemealplanning.ai.RecipeMethodPort;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.dto.ScaledRecipeDTO;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class RecipeWebController {

    private static final Logger log = LoggerFactory.getLogger(RecipeWebController.class);

    private final RecipeService recipeService;
    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final MarkdownRenderer markdownRenderer;
    private final RecipeMethodPort recipeMethodPort;
    private final AiProperties aiProperties;
    private final MessageSource messageSource;

    @ModelAttribute("aiEnabled")
    public boolean aiEnabled() {
        return aiProperties.enabled();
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
        return "redirect:/menu";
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
        prepareFormForRendering((RecipeWebForm) model.getAttribute("recipeForm"));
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
            item.setDisplayAmount(ingredient.displayAmount());
            item.setDisplayUnit(ingredient.displayUnit());
            formItems.add(item);
        }
        form.setItems(formItems);
        prepareFormForRendering(form);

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
            Model model,
            Locale locale) {

        if (bindingResult.hasErrors()) {
            prepareFormForRendering(form);
            populateFormCatalogs(model);
            return "recipes/form";
        }

        try {
            List<RecipeItemCommand> commandItems = toCommandItems(form, bindingResult);
            if (bindingResult.hasErrors()) {
                prepareFormForRendering(form);
                populateFormCatalogs(model);
                return "recipes/form";
            }

            RecipeCreateCommand command = form.toCommand(commandItems);

            RecipeResponseDTO created = recipeService.registerNewRecipe(command);
            redirectAttributes.addFlashAttribute("successMessage", messageSource.getMessage(
                    "flash.recipe.registered", new Object[]{created.title()}, locale));
            return "redirect:/recipes/" + created.id();

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormForRendering(form);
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
            Model model,
            Locale locale) {

        if (bindingResult.hasErrors()) {
            prepareFormForRendering(form);
            model.addAttribute("isEdit", true);
            model.addAttribute("recipeId", id);
            populateFormCatalogs(model);
            return "recipes/form";
        }

        try {
            List<RecipeItemCommand> commandItems = toCommandItems(form, bindingResult);
            if (bindingResult.hasErrors()) {
                prepareFormForRendering(form);
                model.addAttribute("isEdit", true);
                model.addAttribute("recipeId", id);
                populateFormCatalogs(model);
                return "recipes/form";
            }

            RecipeCreateCommand command = form.toCommand(commandItems);

            RecipeResponseDTO updated = recipeService.updateRecipe(id, command);
            redirectAttributes.addFlashAttribute("successMessage", messageSource.getMessage(
                    "flash.recipe.updated", new Object[]{updated.title()}, locale));
            return "redirect:/recipes/" + updated.id();

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormForRendering(form);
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
            RedirectAttributes redirectAttributes,
            Locale locale) {

        recipeService.archiveRecipeFromCookbook(id);
        redirectAttributes.addFlashAttribute("successMessage",
                messageSource.getMessage("flash.recipe.archived", null, locale));
        return "redirect:/recipes";
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/recipes/ai/method")
    public ResponseEntity<Map<String, Object>> suggestMethod(@ModelAttribute("recipeForm") RecipeWebForm form) {
        if (!aiProperties.enabled()) {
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

    /**
     * The ingredient list always ends with one empty row: the user types there and the next blank row
     * follows, so there is no "add row" button and no way to end up with a list that cannot grow.
     * A blank row names no ingredient, so it is not a line item — but a row with an amount and no
     * ingredient is a mistake worth reporting rather than dropping.
     */
    private List<RecipeItemCommand> toCommandItems(RecipeWebForm form, BindingResult bindingResult) {
        List<RecipeItemCommand> commandItems = new ArrayList<>();
        List<RecipeWebForm.RecipeItemWebForm> rows = form.getItems();
        for (int index = 0; index < rows.size(); index++) {
            RecipeWebForm.RecipeItemWebForm item = rows.get(index);
            if (item == null) {
                continue;
            }
            boolean hasTarget = item.getTheoreticalIngredientId() != null;
            if (!hasTarget) {
                if (item.getDisplayAmount() != null) {
                    bindingResult.rejectValue("items[" + index + "].theoreticalIngredientId",
                            "validation.recipeForm.items.missingTarget");
                }
                continue;
            }
            if (item.getDisplayAmount() == null) {
                bindingResult.rejectValue("items[" + index + "].displayAmount",
                        "validation.recipeForm.item.amount.required");
                continue;
            }
            commandItems.add(RecipeItemCommand.ofCanonical(item.getTheoreticalIngredientId(), item.getDisplayAmount(), item.getDisplayUnit()));
        }
        if (commandItems.isEmpty()) {
            bindingResult.reject("validation.recipeForm.items.empty");
        }
        return commandItems;
    }

    /** Drops the trailing blank row the browser submitted and appends exactly one back for the re-render. */
    private void prepareFormForRendering(RecipeWebForm form) {
        List<RecipeWebForm.RecipeItemWebForm> rows = new ArrayList<>();
        for (RecipeWebForm.RecipeItemWebForm item : form.getItems()) {
            if (item == null) {
                continue;
            }
            boolean blank = item.getTheoreticalIngredientId() == null
                    && item.getDisplayAmount() == null;
            if (!blank) {
                rows.add(item);
            }
        }
        rows.add(new RecipeWebForm.RecipeItemWebForm());
        form.setItems(rows);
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
        Locale locale = LocaleContextHolder.getLocale();
        List<TheoreticalIngredient> ingredients = theoreticalIngredientRepository.findAll();
        model.addAttribute("availableIngredients", ingredients);
        model.addAttribute("canonicalIngredients", ingredients);
        List<Map<String, Object>> ingredientOptions = ingredients.stream()
                .map(ing -> Map.<String, Object>of(
                        "id", ing.getId(),
                        "name", localizeIngredientName(ing.getDisplayName(), locale)))
                .toList();
        Map<Long, String> ingredientNamesById = new HashMap<>();
        for (TheoreticalIngredient ing : ingredients) {
            ingredientNamesById.put(ing.getId(), localizeIngredientName(ing.getDisplayName(), locale));
        }
        model.addAttribute("ingredientOptions", ingredientOptions);
        model.addAttribute("ingredientNamesById", ingredientNamesById);
    }

    private String localizeIngredientName(String canonicalName, Locale locale) {
        if (canonicalName == null || canonicalName.isBlank()) {
            return "";
        }
        String slug = Normalizer.normalize(canonicalName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        if (slug.isEmpty()) {
            return canonicalName;
        }
        return messageSource.getMessage("ingredient." + slug, null, canonicalName, locale);
    }
}
