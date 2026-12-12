package hu.nagraggini.budget_tracker.service;

import java.time.LocalDateTime;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

// @Service: jelzi a Springnek, hogy ez egy üzleti/integrációs szolgáltatás (bean),
// amelyet a Spring Security automatikusan megtalál és használ a hitelesítéshez.
@Service
// Megvalósítja a UserDetailsService interfészt, amely a Spring Security
// hivatalos
// felülete a felhasználói adatok betöltésére a bejelentkezési folyamat során.
public class CustomUserDetailsService implements UserDetailsService {

    // final mező: a konstruktoron keresztül kapja meg a UserRepository bean-t,
    // így a referencia a példány létrehozása után már nem módosítható.
    private final UserRepository userRepository;

    // Konstruktor alapú függőséginjektálás (constructor injection):
    // a Spring automatikusan átadja a MongoDB-s UserRepository példányt.
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Segédmetódus: eldönti, hogy a felhasználó beléphet-e.
    // Ha már verifikálta az e-mail-címét, bármikor beléphet; ha még nem,
    // akkor a verificationTokenExpiry (24 órás türelmi idő) lejártáig engedélyezett
    // a belépés.
    private boolean canLogin(User user) {
        if (user.isVerified()) {
            return true;
        }
        return user.getVerificationTokenExpiry() != null
                && LocalDateTime.now().isBefore(user.getVerificationTokenExpiry());
    }

    // A Spring Security bejelentkezéskor ezt a metódust hívja meg a megadott
    // felhasználónévvel
    // (nálunk ez az e-mail-cím). Feladata, hogy visszaadjon egy UserDetails
    // objektumot,
    // vagy UsernameNotFoundException-t dobjon, ha a felhasználó nem létezik.
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Normalizáljuk az e-mailt (szóközök levágása + kisbetűsítés), hogy egyezzen a
        // mentett formátummal.
        // Ha az Optional<User> üres, UsernameNotFoundException-t dobunk, amit a Spring
        // Security
        // sikertelen bejelentkezésként kezel.
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Felhasználó nem található: " + email));

        // Átalakítjuk a saját MongoDB-s User entitásunkat Spring Security UserDetails
        // objektummá.
        // (Teljes csomagnévvel hivatkozunk a Security User osztályra, hogy ne ütközzön
        // a saját User modellünkkel.)
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail()) // Az azonosító/felhasználónév a normalizált e-mail-cím.
                .password(user.getPasswordHash()) // A már BCrypttel hash-elt jelszó (ezzel hasonlítja össze a bevitt
                                                  // jelszót a provider).
                .roles(user.getRole()) // Szerepkör beállítása (pl. "USER" -> Springben ROLE_USER authority lesz
                                       // belőle).
                .disabled(!canLogin(user)) // Ha még nem verifikálta az e-mail-címét és a 24 órás türelmi idő is
                                           // lejárt, a fiók letiltott (disabled = true).
                .build();
    }
}