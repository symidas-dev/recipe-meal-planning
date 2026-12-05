package hr.algebra.recipemealplanning.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class BackNavigationAdviceTest {

    private final BackNavigationAdvice advice = new BackNavigationAdvice();

    @Test
    @DisplayName("Un referer same-origin con query devuelve path + query relativo")
    void keepsPathAndQuery() {
        MockHttpServletRequest request = request("/recipes/1", null, "http://localhost:8080/recipes?page=1&maxCalories=500");

        assertThat(advice.backUrl(request)).isEqualTo("/recipes?page=1&maxCalories=500");
    }

    @Test
    @DisplayName("Un referer de otra página con query se conserva íntegro")
    void keepsMenuQuery() {
        MockHttpServletRequest request = request("/recipes/1", null, "http://localhost:8080/menu?date=2026-10-26");

        assertThat(advice.backUrl(request)).isEqualTo("/menu?date=2026-10-26");
    }

    @Test
    @DisplayName("Un referer cross-origin se descarta")
    void rejectsCrossOrigin() {
        MockHttpServletRequest request = request("/recipes/1", null, "https://evil.example/recipes");

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Sin cabecera Referer no hay destino")
    void rejectsMissingHeader() {
        MockHttpServletRequest request = request("/recipes/1", null, null);

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Un referer que apunta a la propia página se descarta")
    void rejectsSelfReference() {
        MockHttpServletRequest request = request("/recipes/1", "servings=4", "http://localhost:8080/recipes/1?servings=4");

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Un referer de formulario de alta no se usa como destino")
    void rejectsCreateFormSource() {
        MockHttpServletRequest request = request("/recipes/7", null, "http://localhost:8080/recipes/new");

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Un referer de formulario de edición no se usa como destino")
    void rejectsEditFormSource() {
        MockHttpServletRequest request = request("/recipes/7", null, "http://localhost:8080/recipes/7/edit");

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Un referer malformado no rompe la petición")
    void rejectsMalformedReferer() {
        MockHttpServletRequest request = request("/recipes/1", null, "://");

        assertThat(advice.backUrl(request)).isNull();
    }

    @Test
    @DisplayName("Un puerto por defecto no coincide con el puerto real del servidor")
    void rejectsMismatchedDefaultPort() {
        MockHttpServletRequest request = request("/recipes/1", null, "http://localhost/recipes");

        assertThat(advice.backUrl(request)).isNull();
    }

    private MockHttpServletRequest request(String uri, String query, String referer) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setRequestURI(uri);
        request.setQueryString(query);
        if (referer != null) {
            request.addHeader("Referer", referer);
        }
        return request;
    }
}
