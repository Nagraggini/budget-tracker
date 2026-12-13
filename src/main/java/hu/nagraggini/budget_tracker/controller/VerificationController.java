package hu.nagraggini.budget_tracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import hu.nagraggini.budget_tracker.service.UserService;

@RestController
@RequestMapping("/req/signup")
public class VerificationController {

    private final UserService userService;

    public VerificationController(UserService userService) {
        this.userService = userService;
    }

    // E-mailben kapott megerősítő link kezelése: GET /req/signup/verify?token=...
    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        // Ellenőrizzük a tokent és aktiváljuk a felhasználót, ha még nem járt le.
        boolean verified = userService.verifyUser(token);

        if (verified) {
            return ResponseEntity.ok("E-mail-cím sikeresen megerősítve! Most már bejelentkezhetsz.");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Érvénytelen vagy lejárt megerősítő link.");
    }
}