package hr.algebra.recipemealplanning.web.security;

import hr.algebra.recipemealplanning.domain.entity.AppUser;
import hr.algebra.recipemealplanning.domain.enums.UserRole;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class DemoUserSeeder implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoUserSeeder(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = Objects.requireNonNull(appUserRepository, "appUserRepository must not be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder must not be null");
    }

    @Override
    public void run(ApplicationArguments args) {
        if (appUserRepository.count() > 0) {
            return;
        }
        appUserRepository.saveAll(List.of(
                new AppUser("admin", passwordEncoder.encode("Admin123!"), UserRole.ADMIN),
                new AppUser("planner", passwordEncoder.encode("Planner123!"), UserRole.PLANNER),
                new AppUser("viewer", passwordEncoder.encode("Viewer123!"), UserRole.VIEWER)));
    }
}
