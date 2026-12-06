package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.web.security.ApiAuthenticationEntryPoint;
import hr.algebra.recipemealplanning.web.security.CsrfCookieFilter;
import hr.algebra.recipemealplanning.web.security.SpaCsrfTokenRequestHandler;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, MessageSource messageSource) throws Exception {
        http
                // CSRF stays on. The token lives in a readable cookie so the JSON API and Swagger UI can echo
                // it back in X-XSRF-TOKEN; every HTML form still carries the injected _csrf field.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/lang/**", "/css/**", "/error",
                                "/favicon.ico", "/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(entryPoint -> entryPoint
                        .authenticationEntryPoint(new ApiAuthenticationEntryPoint(messageSource)))
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/menu", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }
}
