
package hu.nagraggini.budget_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class AuthPageController {

    @GetMapping("/login")
    public String login() {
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
            @RequestParam String confirmPassword, Model model) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "A két jelszó nem egyezik");
            return "register";
        }
        // A Spring átirányítja a böngészőt a bejelentkezési oldalra.
        // A /login oldal megjelenítését már a meglévő @GetMapping("/login") metódusod
        // végzi.
        return "redirect:/login?registered";
    }
}
