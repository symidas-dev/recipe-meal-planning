package hr.algebra.recipemealplanning.config;

import jakarta.validation.Validator;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * Single source of truth for the languages the UI offers.
 * <p>
 * Adding a language is one bundle plus one entry in {@link #supportedLocales()}; the language switcher is
 * generated from that bean, so no template hardcodes a language name or code.
 */
@Configuration
public class I18nConfiguration {

    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        // A missing key must fail loudly in development instead of silently echoing the code path.
        source.setFallbackToSystemLocale(false);
        source.setUseCodeAsDefaultMessage(false);
        return source;
    }

    @Bean
    public LocaleResolver localeResolver(List<Locale> supportedLocales) {
        return new SupportedLocaleResolver("lang", Duration.ofDays(365), supportedLocales);
    }

    /**
     * Runs before Spring Security so every downstream component sees the same locale.
     */
    @Bean
    public FilterRegistrationBean<LocaleContextFilter> localeContextFilter(LocaleResolver localeResolver) {
        FilterRegistrationBean<LocaleContextFilter> registration =
                new FilterRegistrationBean<>(new LocaleContextFilter(localeResolver));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }

    @Bean
    public List<Locale> supportedLocales() {
        return List.of(Locale.ENGLISH, Locale.forLanguageTag("hr"), Locale.forLanguageTag("es"));
    }

    /**
     * Replaces Boot's validator so that {@code {key}} placeholders in Bean Validation annotations resolve
     * against {@code messages*.properties} and are therefore localized, not only {@code ValidationMessages}.
     */
    @Bean
    public Validator validator(MessageSource messageSource) {
        LocalValidatorFactoryBean factory = new LocalValidatorFactoryBean();
        factory.setValidationMessageSource(messageSource);
        return factory;
    }
}
