package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
@RequestMapping("/admin/ingredients")
@PreAuthorize("hasRole('ADMIN')")
public class AdminWebController {

    private final IngredientCatalogService catalogService;
    private final TheoreticalIngredientRepository ingredientRepository;

    public AdminWebController(
            IngredientCatalogService catalogService,
            TheoreticalIngredientRepository ingredientRepository) {
        this.catalogService = Objects.requireNonNull(catalogService, "catalogService must not be null");
        this.ingredientRepository = Objects.requireNonNull(ingredientRepository, "ingredientRepository must not be null");
    }

    @GetMapping
    public String catalog(Model model) {
        model.addAttribute("ingredients", ingredientRepository.findAll(Sort.by("canonicalName")));
        return "admin/ingredients";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable("id") Long ingredientId, RedirectAttributes redirectAttributes) {
        boolean active = catalogService.toggleActive(ingredientId);
        redirectAttributes.addFlashAttribute("successMessage",
                active ? "Canonical ingredient activated." : "Canonical ingredient deactivated.");
        return "redirect:/admin/ingredients";
    }
}
