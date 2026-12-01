
package hu.nagraggini.budget_tracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import hu.nagraggini.budget_tracker.dto.RegisterRequest;
import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.service.UserService;
import jakarta.validation.Valid;

@RestController // REST API végpontokat kezel,a visszatérő adatokat válaszként küldi.
@RequestMapping("/api/auth") // Közös URL-előtagot határoz meg.
// Teljes URL: POST http://localhost:8080/api/auth/register
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register") // HTTP POST kérést kezel.
    public ResponseEntity<String> register(
            // @ Valid: Elindítja a validációt, vagyis ellenőrzi a DTO-ban megadott
            // szabályokat.
            // @RequestBody: A HTTP-kérés törzsében (body) érkező JSON-adatot Java
            // objektummá alakítja.
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.registerUser(
                request.getEmail(),
                request.getPassword());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Sikeres regisztráció!");
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

}
