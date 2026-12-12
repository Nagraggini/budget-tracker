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
import hu.nagraggini.budget_tracker.service.UserService;
import jakarta.validation.Valid;

// @RestController: jelzi, hogy az osztály REST API végpontokat szolgál ki,
// és a visszatérési értékek közvetlenül HTTP válaszként (pl. JSON vagy szöveg) kerülnek kiküldésre.
@RestController
// @RequestMapping("/api/auth"): minden végpont alapútvonala a "/api/auth"
// előtaggal kezdődik.
@RequestMapping("/api/auth")
public class AuthController {

    // A regisztrációs üzleti logikát a UserService végzi (email normalizálás,
    // BCrypt, verifikációs token).
    private final UserService userService;

    // Konstruktor alapú függőséginjektálás: a Spring automatikusan átadja a
    // UserService bean-t.
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // REST regisztrációs végpont: POST /api/auth/register
    // @Valid: aktiválja a RegisterRequest DTO-n lévő Bean Validation annotációkat
    // (@NotBlank, @Email, @Size).
    // @RequestBody: a kérés JSON törzsét RegisterRequest objektummá alakítja.
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {

        // Átadjuk a beérkezett adatokat a service rétegnek; hiba esetén (pl. foglalt
        // email)
        // a GlobalExceptionHandler kapja el a kivételt és ad megfelelő HTTP
        // státuszkódot.
        userService.registerUser(
                request.getEmail(),
                request.getPassword());

        // 201 Created válasszal jelezzük, hogy a felhasználó létrejött és a
        // verifikációs email elindult.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Sikeres regisztráció! Kérjük, erősítsd meg az e-mail-címedet a kiküldött linkkel.");
    }

    // CSRF token lekérdező végpont: GET /api/auth/csrf
    // Visszaadja az aktuális CsrfToken objektumot a kliens/tesztelő számára.
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}