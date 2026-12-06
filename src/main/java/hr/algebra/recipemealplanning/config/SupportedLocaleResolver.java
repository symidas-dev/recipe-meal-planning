package hr.algebra.recipemealplanning.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.LocaleResolver;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Resolves the UI language from the {@code lang} cookie, then from {@code Accept-Language}, then the default.
 * <p>
 * Only languages present in the configured list are honoured, so an arbitrary cookie value or header cannot
 * select a locale without a bundle. Setting the locale writes the cookie so the choice survives the session.
 */
public class SupportedLocaleResolver implements LocaleResolver {

    private static final String ACCEPT_LANGUAGE = "Accept-Language";

    private final String cookieName;
    private final Duration cookieMaxAge;
    private final List<Locale> supportedLocales;
    private final Locale defaultLocale;

    public SupportedLocaleResolver(String cookieName, Duration cookieMaxAge, List<Locale> supportedLocales) {
        this.cookieName = Objects.requireNonNull(cookieName, "cookieName must not be null");
        this.cookieMaxAge = Objects.requireNonNull(cookieMaxAge, "cookieMaxAge must not be null");
        this.supportedLocales = List.copyOf(Objects.requireNonNull(supportedLocales, "supportedLocales must not be null"));
        if (this.supportedLocales.isEmpty()) {
            throw new IllegalArgumentException("supportedLocales must not be empty");
        }
        this.defaultLocale = this.supportedLocales.get(0);
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Optional<Locale> fromCookie = cookieValue(request).flatMap(this::match);
        if (fromCookie.isPresent()) {
            return fromCookie.get();
        }
        // Only a real header counts: without it the container reports the JVM default, which would make the
        // language depend on how the server machine is configured.
        if (request.getHeader(ACCEPT_LANGUAGE) != null) {
            for (Locale candidate : Collections.list(request.getLocales())) {
                Optional<Locale> match = match(candidate.toLanguageTag());
                if (match.isPresent()) {
                    return match.get();
                }
            }
        }
        return defaultLocale;
    }

    @Override
    public void setLocale(@Nullable HttpServletRequest request, HttpServletResponse response, @Nullable Locale locale) {
        if (locale == null || !supportedLocales.contains(locale)) {
            return;
        }
        Cookie cookie = new Cookie(cookieName, locale.toLanguageTag());
        cookie.setPath("/");
        cookie.setMaxAge((int) cookieMaxAge.toSeconds());
        cookie.setHttpOnly(false);
        response.addCookie(cookie);
    }

    private Optional<String> cookieValue(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> cookieName.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst();
    }

    private Optional<Locale> match(String languageTag) {
        Locale candidate = Locale.forLanguageTag(languageTag);
        return supportedLocales.stream()
                .filter(supported -> supported.toLanguageTag().equals(candidate.toLanguageTag()))
                .findFirst();
    }
}
