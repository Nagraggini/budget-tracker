package hu.nagraggini.budget_tracker.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

// Ez egy Service komponens.
@Service
public class UserService {

    // A repository referenciája a konstruktorban kap értéket, később nem cserélhető
    // le.
    private final UserRepository userRepository;

    // Konstruktor: a Spring automatikusan átadja a szükséges UserRepository
    // példányt.
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {
        // return: továbbadjuk a repository által visszaadott Optional<User> értéket.
        return userRepository.findByEmail(email);
    }
}