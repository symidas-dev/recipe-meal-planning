package hr.algebra.recipemealplanning.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.i18n.SimpleLocaleContext;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Publishes the resolved locale on the request and in {@link LocaleContextHolder}.
 * <p>
 * Without it the container reports the JVM locale whenever a client sends no {@code Accept-Language}, so Bean
 * Validation messages, flash messages and security problem documents would follow the server machine instead of
 * the user's {@code lang} cookie. It runs first in the chain, before Spring Security and Spring MVC.
 */
public class LocaleContextFilter extends OncePerRequestFilter {

    private final LocaleResolver localeResolver;

    public LocaleContextFilter(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        Locale locale = localeResolver.resolveLocale(request);
        LocaleContext previous = LocaleContextHolder.getLocaleContext();
        LocaleContextHolder.setLocaleContext(new SimpleLocaleContext(locale), true);
        try {
            chain.doFilter(new LocaleAwareRequest(request, locale), response);
        } finally {
            LocaleContextHolder.setLocaleContext(previous, true);
        }
    }

    private static final class LocaleAwareRequest extends HttpServletRequestWrapper {

        private final Locale locale;

        private LocaleAwareRequest(HttpServletRequest request, Locale locale) {
            super(request);
            this.locale = locale;
        }

        @Override
        @NonNull
        public Locale getLocale() {
            return locale;
        }

        @Override
        @NonNull
        public java.util.Enumeration<Locale> getLocales() {
            return Collections.enumeration(List.of(locale));
        }
    }
}
