package hu.nagraggini.budget_tracker.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

@Service // A UserDetailsService interfészt implementálja.
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    // A loadUserByUsername() metódust a Spring Security hívja meg bejelentkezéskor.
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Az email alapján megkeresi a felhasználót a MongoDB-ben.
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> {
                    return new UsernameNotFoundException(
                            "Felhasználó nem található: " + email);
                });

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                // A BCrypt hash-t visszaadja a Spring Security számára.
                .password(user.getPasswordHash())
                // A roles() segítségével beállítja a felhasználó szerepkörét.
                .roles(user.getRole())
                .build();
    }
}