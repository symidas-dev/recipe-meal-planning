package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.AppUser;
import hr.algebra.recipemealplanning.domain.enums.UserRole;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserAccountServiceTest {

    private final AppUserRepository repository = mock(AppUserRepository.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserAccountService service = new UserAccountService(repository, passwordEncoder);

    @Test
    @DisplayName("register hashea la contrasena y asigna el rol VIEWER")
    void registerHashesPasswordAndDefaultRole() {
        service.register("  Student ", "secret123");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(repository).saveAndFlush(captor.capture());

        AppUser saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("student");
        assertThat(passwordEncoder.matches("secret123", saved.getPasswordHash())).isTrue();
        assertThat(saved.getPasswordHash()).isNotEqualTo("secret123");
        assertThat(saved.getRole()).isEqualTo(UserRole.VIEWER);
    }

    @Test
    @DisplayName("register rechaza un username ya registrado")
    void registerRejectsDuplicateUsername() {
        when(repository.existsByUsername("taken")).thenReturn(true);

        assertThatThrownBy(() -> service.register("Taken", "secret123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username already registered.");

        verify(repository, never()).saveAndFlush(any(AppUser.class));
    }
}
