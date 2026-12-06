package hr.algebra.recipemealplanning.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.servlet.LocaleResolver;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Switches the request locale through the cookie resolver and bounces back to the page the user came from.
 * <p>
 * Unknown languages are ignored rather than persisted. Only same-origin referrers are honoured (path and
 * query only), which rules out open redirects.
 */
@Controller
@RequiredArgsConstructor
public class LocaleController {

    private static final String REFERER_HEADER = "Referer";
    private static final String FALLBACK = "/menu";

    private final LocaleResolver localeResolver;
    private final List<Locale> supportedLocales;

    @GetMapping("/lang/{code}")
    public String switchLocale(
            @PathVariable("code") String code,
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestHeader(value = REFERER_HEADER, required = false) String referer) {

        Locale target = Locale.forLanguageTag(code);
        if (supportedLocales.contains(target)) {
            localeResolver.setLocale(request, response, target);
        }
        return "redirect:" + destination(request, referer);
    }

    private String destination(HttpServletRequest request, String referer) {
        if (referer == null || referer.isBlank()) {
            return FALLBACK;
        }
        String reference = referer.trim();
        if (reference.startsWith("/") && !reference.startsWith("//")) {
            return reference;
        }

        URI uri;
        try {
            uri = URI.create(reference);
        } catch (IllegalArgumentException malformed) {
            return FALLBACK;
        }
        if (!isSameOrigin(uri, request)) {
            return FALLBACK;
        }
        String path = uri.getRawPath();
        if (path == null || path.isEmpty()) {
            return FALLBACK;
        }
        String query = uri.getRawQuery();
        return query == null || query.isEmpty() ? path : path + "?" + query;
    }

    private boolean isSameOrigin(URI uri, HttpServletRequest request) {
        return uri.getScheme() != null && uri.getHost() != null
                && uri.getScheme().equalsIgnoreCase(request.getScheme())
                && uri.getHost().equalsIgnoreCase(request.getServerName())
                && effectivePort(uri) == request.getServerPort();
    }

    private int effectivePort(URI uri) {
        if (uri.getPort() != -1) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
