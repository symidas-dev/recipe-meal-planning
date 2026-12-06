package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.model.Barcode;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.PantryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/pantry")
@RequiredArgsConstructor
public class PantryWebController {

    private final RawIngredientRepository rawIngredientRepository;
    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final PantryService pantryService;
    private final MessageSource messageSource;

    @ModelAttribute("activeNav")
    public String activeNav() {
        return "pantry";
    }

    @GetMapping
    public String showPantry(
            @RequestParam(name = "barcode", required = false) String barcode,
            Model model,
            Locale locale) {

        List<RawIngredient> batches;
        if (barcode != null && !barcode.isBlank()) {
            try {
                Barcode scanned = new Barcode(barcode.trim());
                batches = rawIngredientRepository.findByBarcode(scanned);
            } catch (IllegalArgumentException ex) {
                model.addAttribute("barcodeError", messageSource.getMessage(
                        "pantry.list.barcodeError", new Object[]{ex.getMessage()}, locale));
                batches = rawIngredientRepository.findAllWithTheoretical();
            }
        } else {
            batches = rawIngredientRepository.findAllWithTheoretical();
        }

        model.addAttribute("batches", batches);
        model.addAttribute("searchedBarcode", barcode);
        return "pantry/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public String newBatch(Model model) {
        PantryBatchForm form = new PantryBatchForm();
        form.setPurchaseDate(LocalDate.now());
        return renderForm(model, form);
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public String createBatch(
            @Valid @ModelAttribute("batchForm") PantryBatchForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        if (form.getBarcodeEan13() != null && !form.getBarcodeEan13().isBlank()) {
            try {
                Barcode.of(form.getBarcodeEan13());
            } catch (IllegalArgumentException ex) {
                bindingResult.rejectValue("barcodeEan13", "barcode.invalid", ex.getMessage());
            }
        }

        if (bindingResult.hasErrors()) {
            return renderForm(model, form);
        }

        try {
            pantryService.addBatch(form.toCommand());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return renderForm(model, form);
        }

        redirectAttributes.addFlashAttribute("successMessage",
                messageSource.getMessage("flash.pantry.batchAdded", null, locale));
        return "redirect:/pantry";
    }

    private String renderForm(Model model, PantryBatchForm form) {
        model.addAttribute("batchForm", form);
        model.addAttribute("activeIngredients", theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc());
        return "pantry/form";
    }
}
