
package hu.nagraggini.budget_tracker.controller;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.service.UserService;

@Controller
public class AuthPageController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthPageController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
            Model model) {

        Optional<User> user = userService.findByEmail(email);
        if (user.isEmpty()) {
            model.addAttribute("errorMessage", "Felhasználó nem található!");
            return "login";
        }

        if (!passwordEncoder.matches(password, user.get().getPasswordHash())) {
            return "home";
        }
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register") // Fogadja a POST kérést.
    // @RequestParam: átveszi a HTML-ből érkező értéket.
    // Model model: segítségével adatot, például hibaüzenetet adhatsz át a Thymeleaf
    // oldalnak.
    public String registration(@RequestParam String email, @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(emailRegex)) {
            model.addAttribute("errorMessage", "Az email cím formátuma nem megfelelő!");
            return "register";
        }

        if (email.isBlank()) {
            model.addAttribute("errorMessage", "Az email cím megadása kötelező!");

            // Maradunk a "/register" oldalon.
            return "register";
        }

        if (password.isBlank()) {
            model.addAttribute("errorMessage", "A jelszó mező nem lehet üres!");

            // Maradunk a "/register" oldalon.
            return "register";
        }

        if (password.length() < 8) {
            model.addAttribute("errorMessage", "A jelszónak legalább 8 karakter hosszúnak kell lennie!");

            // Maradunk a "/register" oldalon.
            return "register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "A két jelszó nem egyezik!");

            // Maradunk a "/register" oldalon.
            return "register";
        }

        try {
            // Maga a regisztráció.
            userService.registerUser(email, password);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "A megadott email cím már regisztrálva van!");
            return "register";
        }
        // A Spring átirányítja a böngészőt a bejelentkezési oldalra.
        // A /login oldal megjelenítését már a meglévő @GetMapping("/login") metódusod
        // végzi.
        return "redirect:/login?registered";
    }
}
