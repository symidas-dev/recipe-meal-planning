package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.AppUser;
import hr.algebra.recipemealplanning.domain.enums.UserRole;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
@Transactional
@RequiredArgsConstructor
public class UserAccountService {

    private static final String DUPLICATE_USERNAME = "Username already registered.";

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(String username, String rawPassword) {
        String normalized = Objects.requireNonNull(username, "username must not be null").trim().toLowerCase(Locale.ROOT);
        if (appUserRepository.existsByUsername(normalized)) {
            throw new IllegalArgumentException(DUPLICATE_USERNAME);
        }
        try {
            appUserRepository.saveAndFlush(new AppUser(
                    normalized,
                    passwordEncoder.encode(Objects.requireNonNull(rawPassword, "rawPassword must not be null")),
                    UserRole.VIEWER));
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(DUPLICATE_USERNAME);
        }
    }
}
