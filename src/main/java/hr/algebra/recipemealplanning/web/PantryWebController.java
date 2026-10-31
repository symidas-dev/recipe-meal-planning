package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.model.Barcode;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.ModelAttribute;
@Controller
@RequestMapping("/pantry")
public class PantryWebController {

    private final RawIngredientRepository rawIngredientRepository;

    public PantryWebController(RawIngredientRepository rawIngredientRepository) {
        this.rawIngredientRepository = Objects.requireNonNull(rawIngredientRepository, "rawIngredientRepository must not be null");
    }

    @ModelAttribute("activeNav")
    public String activeNav() {
        return "pantry";
    }

    @GetMapping
    public String showPantry(
            @RequestParam(name = "barcode", required = false) String barcode,
            Model model) {

        List<RawIngredient> batches;
        if (barcode != null && !barcode.isBlank()) {
            try {
                Barcode scanned = new Barcode(barcode.trim());
                batches = rawIngredientRepository.findByBarcode(scanned);
            } catch (IllegalArgumentException ex) {
                model.addAttribute("barcodeError", "Invalid GS1 EAN-13 barcode: " + ex.getMessage());
                batches = rawIngredientRepository.findAllWithTheoretical();
            }
        } else {
            batches = rawIngredientRepository.findAllWithTheoretical();
        }

        model.addAttribute("batches", batches);
        model.addAttribute("searchedBarcode", barcode);
        return "pantry/list";
    }
}
