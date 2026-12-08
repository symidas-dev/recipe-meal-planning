package hr.algebra.recipemealplanning.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Locale;

/**
 * Exposes the configured languages, the localized date pattern, and the AI feature toggle to every template,
 * so neither the switcher, a date formatter, nor form controls hardcode them or pull AI services into web controllers.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final List<Locale> supportedLocales;
    private final MessageSource messageSource;
    private final boolean aiEnabled;

    public GlobalModelAttributes(
            List<Locale> supportedLocales,
            MessageSource messageSource,
            @Value("${app.ai.enabled:true}") boolean aiEnabled) {
        this.supportedLocales = supportedLocales;
        this.messageSource = messageSource;
        this.aiEnabled = aiEnabled;
    }

    @ModelAttribute("supportedLocales")
    public List<Locale> supportedLocales() {
        return supportedLocales;
    }

    @ModelAttribute("datePattern")
    public String datePattern(Locale locale) {
        return messageSource.getMessage("date.pattern", null, locale);
    }

    @ModelAttribute("aiEnabled")
    public boolean aiEnabled() {
        return aiEnabled;
    }
}
