package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import hr.algebra.recipemealplanning.service.UserAccountService;
import hr.algebra.recipemealplanning.web.security.DatabaseUserDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfiguration.class, DatabaseUserDetailsService.class, I18nConfiguration.class})
@DisplayName("i18n: cookie, LocaleChangeInterceptor, bundles and the switcher")
class I18nWebTest {

    private static final Locale CROATIAN = Locale.forLanguageTag("hr");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @MockitoBean
    private UserAccountService accountService;

    @Test
    @DisplayName("The lang cookie wins over the request locale")
    void cookieWinsOverRequestLocale() throws Exception {
        mockMvc.perform(get("/login").locale(Locale.ENGLISH).header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .cookie(new jakarta.servlet.http.Cookie("lang", "hr")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pristupite svojoj kuharici")))
                .andExpect(content().string(not(containsString("Sign in - Atelier Culinaire"))));
    }

    @Test
    @DisplayName("An unsupported language falls back to English")
    void unsupportedLanguageFallsBack() throws Exception {
        mockMvc.perform(get("/login").cookie(new jakarta.servlet.http.Cookie("lang", "de")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign in - Atelier Culinaire")));
    }

    @Test
    @DisplayName("Bean Validation messages come from the bundle, not from the annotations")
    void validationMessagesAreLocalized() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .cookie(new jakarta.servlet.http.Cookie("lang", "hr"))
                        .param("username", "")
                        .param("password", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Korisničko ime je obavezno")))
                .andExpect(content().string(containsString("Lozinka je obavezna")));
    }

    @Test
    @DisplayName("The cookie alone drives validation and page text, with no Accept-Language header")
    void cookieAloneDrivesTheLocale() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .cookie(new jakarta.servlet.http.Cookie("lang", "hr"))
                        .param("username", "")
                        .param("password", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Korisničko ime je obavezno")))
                .andExpect(content().string(containsString("lang=\"hr\"")));
    }

    @Test
    @DisplayName("GET /login?lang=hr renders Croatian and writes the lang cookie")
    void switchLocaleToCroatianWritesCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/login").param("lang", "hr"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pristupite svojoj kuharici")))
                .andReturn();

        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
                .anyMatch(cookie -> cookie.startsWith("lang=hr"));
    }

    @Test
    @DisplayName("GET /login?lang=en with lang=hr cookie renders English and writes the lang cookie")
    void switchLocaleToEnglishWritesCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/login")
                        .cookie(new jakarta.servlet.http.Cookie("lang", "hr"))
                        .param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign in - Atelier Culinaire")))
                .andReturn();

        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
                .anyMatch(cookie -> cookie.startsWith("lang=en"));
    }

    @Test
    @DisplayName("The switcher is generated from the supported locale list")
    void switcherListsEveryLocale() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"?lang=en\"")))
                .andExpect(content().string(containsString("href=\"?lang=hr\"")))
                .andExpect(content().string(not(containsString("español"))));
    }

    @Test
    @DisplayName("The page declares its own language")
    void htmlLangMatchesTheLocale() throws Exception {
        mockMvc.perform(get("/login").cookie(new jakarta.servlet.http.Cookie("lang", "hr")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"hr\"")));
    }
}
