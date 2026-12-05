package hr.algebra.recipemealplanning.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be 3-30 characters")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "Only letters, digits, dots, underscores and hyphens")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 72, message = "Password must be 6-72 characters")
    private String password;

    @NotBlank(message = "Repeat the password")
    private String confirmPassword;

    @jakarta.validation.constraints.AssertTrue(message = "Passwords do not match.")
    public boolean isPasswordConfirmed() {
        return java.util.Objects.equals(password, confirmPassword);
    }
}
