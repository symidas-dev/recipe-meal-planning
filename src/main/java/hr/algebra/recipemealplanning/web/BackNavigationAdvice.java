package hr.algebra.recipemealplanning.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.net.URI;
import java.util.Objects;

/**
 * Resolves the target of in-app back arrows from the {@code Referer} header of the current request.
 * <p>
 * Exposes the model attribute {@code backUrl} as a site-relative path plus query, or {@code null} when no
 * safe previous page can be derived. Templates fall back to their fixed route through the Thymeleaf
 * elvis operator, so degradation is automatic.
 * <p>
 * Only same-origin referrers are accepted and only the path/query is returned, which rules out open
 * redirects. Sources that render a form ({@code /new}, {@code /edit}) are excluded: after a successful save
 * the user lands on a redirect, and the back arrow must not send them into an empty form again.
 */
@ControllerAdvice
public class BackNavigationAdvice {

    private static final String REFERER_HEADER = "Referer";

    @ModelAttribute("backUrl")
    public String backUrl(HttpServletRequest request) {
        String referrer = request.getHeader(REFERER_HEADER);
        if (referrer == null || referrer.isBlank()) {
            return null;
        }

        URI uri;
        try {
            uri = URI.create(referrer.trim());
        } catch (IllegalArgumentException malformed) {
            return null;
        }

        if (!isSameOrigin(uri, request)) {
            return null;
        }

        String path = uri.getRawPath();
        if (path == null || path.isEmpty() || isFormSource(path)) {
            return null;
        }

        String query = blankToNull(uri.getRawQuery());
        if (path.equals(request.getRequestURI()) && Objects.equals(query, blankToNull(request.getQueryString()))) {
            return null;
        }

        return query == null ? path : path + "?" + query;
    }

    private boolean isSameOrigin(URI uri, HttpServletRequest request) {
        if (uri.getScheme() == null || uri.getHost() == null) {
            return false;
        }
        return uri.getScheme().equalsIgnoreCase(request.getScheme())
                && uri.getHost().equalsIgnoreCase(request.getServerName())
                && effectivePort(uri) == request.getServerPort();
    }

    private int effectivePort(URI uri) {
        if (uri.getPort() != -1) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }

    private boolean isFormSource(String path) {
        return path.endsWith("/new") || path.endsWith("/edit");
    }

    private String blankToNull(String value) {
        return (value == null || value.isEmpty()) ? null : value;
    }
}
