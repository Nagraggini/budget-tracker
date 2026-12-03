package hu.nagraggini.budget_tracker.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

// Ez egy Service komponens.
@Service
public class UserService {

    // A repository referenciája a konstruktorban kap értéket, később nem cserélhető
    // le.
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Konstruktor: a Spring automatikusan átadja a szükséges UserRepository
    // példányt.
    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        // Ez a constructor injection, vagyis konstruktoron keresztüli
        // függőséginjektálás.
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Felhasználó keresése e-mail alapján
    public Optional<User> findByEmail(String email) {
        // return: továbbadjuk a repository által visszaadott Optional<User> értéket.
        /*
         * Optional<User>
         * Azt jelenti, hogy a keresés eredménye lehet felhasználó, de lehet üres is.
         */
        return userRepository.findByEmail(email);
    }

    // Új felhasználó regisztrálása
    public User registerUser(String email, String rawPassword) {

        // Mindent kisbetűre állítunk.
        String normalizedEmail = email.trim().toLowerCase();

        try {
            
        // Ellenőrizzük, hogy létezik-e már az e-mail-cím
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException(
                    "Ez az e-mail-cím már regisztrálva van!");
        }

        // Jelszó hash-elése BCrypt segítségével.
        String passwordHash = passwordEncoder.encode(rawPassword);
        // Felhasználó létrehozása.
        User user = new User(
                normalizedEmail,
                passwordHash,
                "USER",
                "HUF",
                "dark");

        // Mentés MongoDB-be.
        return userRepository.save(user);
    }

}