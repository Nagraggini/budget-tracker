package hu.nagraggini.budget_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Jelzi, hogy webes kéréseket kezelő osztályról van szó.
@Controller
public class HomeController {

    @GetMapping("/") // A főoldal URL-jét kezeli.
    public String home() {
        return "home"; // A Thymeleaf megkeresi a templates/home.html fájlt.
    }
}