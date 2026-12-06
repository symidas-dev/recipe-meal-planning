package hr.algebra.recipemealplanning.web;

import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Locale;

/**
 * Exposes the configured languages and the localized date pattern to every template, so neither the switcher
 * nor a date formatter hardcodes a list or a pattern.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final List<Locale> supportedLocales;
    private final MessageSource messageSource;

    public GlobalModelAttributes(List<Locale> supportedLocales, MessageSource messageSource) {
        this.supportedLocales = supportedLocales;
        this.messageSource = messageSource;
    }

    @ModelAttribute("supportedLocales")
    public List<Locale> supportedLocales() {
        return supportedLocales;
    }

    @ModelAttribute("datePattern")
    public String datePattern(Locale locale) {
        return messageSource.getMessage("date.pattern", null, locale);
    }
}
