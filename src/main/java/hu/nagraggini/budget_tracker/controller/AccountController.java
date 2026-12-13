package hu.nagraggini.budget_tracker.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/account/delete-account")
public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showDeleteConfirmation(Authentication authentication, Model model) {
        User currentUser = resolveCurrentUser(authentication);
        model.addAttribute("userEmail", currentUser.getEmail());
        return "account/delete-account";
    }

    @PostMapping
    public String deleteAccount(Authentication authentication, HttpServletRequest request) {
        User currentUser = resolveCurrentUser(authentication);
        userService.deleteUserById(currentUser.getId());

        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login?accountDeleted";
    }

    private User resolveCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Nincs bejelentkezett felhasználó.");
        }

        // Ha a principal neve az e-mail-cím (a szokásos Spring Security beállítás
        // szerint):
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("A felhasználó nem található."));
    }
}