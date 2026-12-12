package hu.nagraggini.budget_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import hu.nagraggini.budget_tracker.service.UserService;

// @Controller: böngészős (HTML / Thymeleaf nézeteket visszaadó) webes vezérlő.
@Controller
public class AuthPageController {

    // Felhasználókezelési és regisztrációs műveletekhez injektált szolgáltatás.
    private final UserService userService;

    // Konstruktor alapú függőséginjektálás.
    public AuthPageController(UserService userService) {
        this.userService = userService;
    }

    // Megjeleníti a bejelentkezési oldalt (templates/login.html).
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Megjeleníti a regisztrációs oldalt (templates/register.html).
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // Feldolgozza a böngészős regisztrációs űrlap (POST /register) beküldését.
    // @RequestParam: kiolvassa az űrlapmezők értékeit.
    // Model: adatokat (pl. hibaüzenetet) ad át a Thymeleaf sablonnak.
    @PostMapping("/register")
    public String registration(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        // Alapvető e-mail formátum minta a felhasználóbarát űrlap-visszajelzéshez.
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        // Kötelező e-mail mező ellenőrzése.
        if (email == null || email.isBlank()) {
            model.addAttribute("errorMessage", "Az email cím megadása kötelező!");
            return "register";
        }

        // E-mail cím formátumának ellenőrzése.
        if (!email.trim().matches(emailRegex)) {
            model.addAttribute("errorMessage", "Az email cím formátuma nem megfelelő!");
            return "register";
        }

        // Üres jelszó ellenőrzése.
        if (password == null || password.isBlank()) {
            model.addAttribute("errorMessage", "A jelszó mező nem lehet üres!");
            return "register";
        }

        // Minimális jelszóhossz ellenőrzése.
        if (password.length() < 8) {
            model.addAttribute("errorMessage", "A jelszónak legalább 8 karakter hosszúnak kell lennie!");
            return "register";
        }

        // A jelszó és a megerősítő jelszó egyezőségének ellenőrzése.
        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "A két jelszó nem egyezik!");
            return "register";
        }

        try {
            // Meghívjuk a központi regisztrációs logikát (BCrypt hash + verifikációs token
            // + email küldés).
            userService.registerUser(email, password);
        } catch (IllegalArgumentException e) {
            // Ha már létezik ilyen e-mail-cím, visszaküldjük a regisztrációs nézetet
            // hibaüzenettel.
            model.addAttribute("errorMessage", "A megadott email cím már regisztrálva van!");
            return "register";
        }

        // Sikeres regisztráció után átirányítunk a /login oldalra; a ?registered
        // paraméterrel
        // a sablon jelezheti, hogy érdemes ellenőrizni a postaládát a verifikációs
        // linkért.
        return "redirect:/login?registered";
    }
}