package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.AppUser;
import hr.algebra.recipemealplanning.domain.enums.UserRole;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import hr.algebra.recipemealplanning.service.UserAccountService;
import hr.algebra.recipemealplanning.web.security.DatabaseUserDetailsService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AuthController.class)
@Import({SecurityConfiguration.class, DatabaseUserDetailsService.class, I18nConfiguration.class})
class AuthWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @MockitoBean
    private UserAccountService accountService;

    @Test
    @DisplayName("una peticion anonima a una ruta protegida redirige a /login")
    void anonymousRequestRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/recipes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("GET /login renderiza el formulario de acceso")
    void loginPageRenders() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("GET /register renderiza el formulario de alta")
    void registerPageRenders() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    @DisplayName("POST /login con credenciales validas autentica y redirige al plan semanal")
    void successfulLoginRedirectsToWeeklyMenu() throws Exception {
        when(appUserRepository.findByUsername("planner"))
                .thenReturn(Optional.of(new AppUser("planner", passwordEncoder.encode("Planner123!"), UserRole.PLANNER)));

        mockMvc.perform(formLogin().user("planner").password("Planner123!"))
                .andExpect(authenticated().withUsername("planner"))
                .andExpect(redirectedUrl("/menu"));
    }

    @Test
    @DisplayName("POST /login con contrasena incorrecta redirige a /login?error")
    void wrongPasswordReturnsLoginError() throws Exception {
        when(appUserRepository.findByUsername("planner"))
                .thenReturn(Optional.of(new AppUser("planner", passwordEncoder.encode("Planner123!"), UserRole.PLANNER)));

        mockMvc.perform(formLogin().user("planner").password("nope"))
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("POST /register valido delega en el servicio y redirige a /login?registered")
    void validRegistrationRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "student")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(accountService).register("student", "secret123");
    }

    @Test
    @DisplayName("POST /register con contrasenas distintas re-renderiza el formulario")
    void passwordMismatchReRendersForm() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "student")
                        .param("password", "secret123")
                        .param("confirmPassword", "other"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "passwordConfirmed"));

        verifyNoInteractions(accountService);
    }

    @Test
    @DisplayName("POST /register con username duplicado re-renderiza con error en el campo")
    void duplicateUsernameReRendersForm() throws Exception {
        doThrow(new IllegalArgumentException("Username already registered."))
                .when(accountService).register("taken", "secret123");

        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "taken")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "username"));
    }
}
