
package hu.nagraggini.budget_tracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Az e-mail-cím megadása kötelező!")
    @Email(message = "Érvényes e-mail-címet adj meg!")
    private String email;

    @NotBlank(message = "A jelszó megadása kötelező!")
    @Size(min = 8, message = "A jelszónak legalább 8 karakter hosszúnak kell lennie!")
    private String password;

    public RegisterRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
