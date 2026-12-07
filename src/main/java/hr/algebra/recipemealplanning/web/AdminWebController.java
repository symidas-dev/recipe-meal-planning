package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin/ingredients")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminWebController {

    private final IngredientCatalogService catalogService;
    private final TheoreticalIngredientRepository ingredientRepository;
    private final MessageSource messageSource;

    @GetMapping
    public String catalog(Model model) {
        model.addAttribute("ingredients",
                ingredientRepository.findAll(Sort.by(TheoreticalIngredient::getCanonicalName)));
        return "admin/ingredients";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(
            @PathVariable("id") Long ingredientId,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        boolean active = catalogService.toggleActive(ingredientId);
        redirectAttributes.addFlashAttribute("successMessage", messageSource.getMessage(
                active ? "flash.admin.ingredientActivated" : "flash.admin.ingredientDeactivated", null, locale));
        return "redirect:/admin/ingredients";
    }
}
