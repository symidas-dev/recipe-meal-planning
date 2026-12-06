package hr.algebra.recipemealplanning.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "{validation.register.username.required}")
    @Size(min = 3, max = 30, message = "{validation.register.username.size}")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "{validation.register.username.pattern}")
    private String username;

    @NotBlank(message = "{validation.register.password.required}")
    @Size(min = 6, max = 72, message = "{validation.register.password.size}")
    private String password;

    @NotBlank(message = "{validation.register.confirmPassword.required}")
    private String confirmPassword;

    @jakarta.validation.constraints.AssertTrue(message = "{validation.register.passwordConfirmed}")
    public boolean isPasswordConfirmed() {
        return java.util.Objects.equals(password, confirmPassword);
    }
}
