package hu.nagraggini.budget_tracker.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

// @Service: jelzi a Springnek, hogy ez egy üzleti logikát (service réteget) megvalósító komponens,
// amelyből automatikusan bean-t hoz létre és injektálható más osztályokba (pl. controllerekbe).
@Service
public class UserService {

    // A verifikációs link érvényességi ideje órában megadva (24 óra).
    private static final long VERIFICATION_TOKEN_HOURS = 24L;

    // final mezők: a konstruktorban kapnak értéket, így futás közben nem
    // cserélhetők le véletlenül.
    private final UserRepository userRepository; // Adatbázis-műveletek (MongoDB) a User dokumentumokon.
    private final PasswordEncoder passwordEncoder; // Jelszavak biztonságos hash-eléséhez (BCrypt).
    private final EmailService emailService; // Verifikációs és egyéb rendszer-emailek kiküldéséhez.

    // Konstruktor alapú függőséginjektálás (constructor injection):
    // a Spring automatikusan átadja a szükséges bean-eket a osztály
    // példányosításakor.
    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Felhasználó megkeresése e-mail-cím alapján.
    // Normalizáljuk az e-mailt (szóközök levágása + kisbetűsítés), hogy a keresés
    // mindig egységes legyen.
    // Optional<User> tér vissza: vagy talál felhasználót, vagy üres
    // (Optional.empty()), így elkerülhető a NullPointerException.
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase());
    }

    // Új felhasználó regisztrálása és az email-verifikációs folyamat elindítása.
    public User registerUser(String email, String rawPassword) {
        // Egységes formátumra hozzuk az e-mail-címet (pl. " Test@Mail.com " ->
        // "test@mail.com").
        String normalizedEmail = email.trim().toLowerCase();

        // Ellenőrizzük, hogy foglalt-e már az e-mail-cím a MongoDB-ben.
        // Ha igen, IllegalArgumentException-t dobunk (amit a GlobalExceptionHandler 409
        // Conflict válasszá alakíthat).
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException(
                    "Ez az e-mail-cím már regisztrálva van!");
        }

        // Soha nem tárolunk nyers (plain text) jelszót: a PasswordEncoder (BCrypt)
        // egyedi salt-tal hash-eli.
        String passwordHash = passwordEncoder.encode(rawPassword);

        // Véletlenszerű, egyedi token generálása a verifikációs linkhez.
        String verificationToken = UUID.randomUUID().toString();

        // Új User példány létrehozása alapértelmezett szerepkörrel ("USER"), pénznemmel
        // ("HUF") és témával ("dark").
        User user = new User(
                normalizedEmail,
                passwordHash,
                "USER",
                "HUF",
                "dark");

        // A fiók addig nem hitelesített (verified = false), amíg a felhasználó rá nem
        // kattint a verifikációs linkre.
        user.setVerified(false);
        user.setVerificationToken(verificationToken);
        // Beállítjuk a token lejárati időpontját (jelenlegi idő + 24 óra).
        user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_HOURS));

        // Elmentjük a felhasználót a MongoDB adatbázisba.
        User savedUser = userRepository.save(user);

        // Elküldjük a verifikációs emailt.
        /*
         * emailService.sendVerificationEmail(
         * savedUser.getEmail(),
         * verificationToken);
         */

        // Visszaadjuk a mentett User objektumot.
        return savedUser;
    }

    // E-mail-cím megerősítése a linkben kapott token alapján.
    // Igaz értékkel tér vissza, ha a verifikáció sikeres; hamissal, ha érvénytelen
    // vagy lejárt a token.
    public boolean verifyUser(String token) {
        // Megkeressük a tokenhez tartozó felhasználót.
        Optional<User> userOpt = userRepository.findByVerificationToken(token);
        if (userOpt.isEmpty()) {
            return false; // Nem létezik ilyen verifikációs token.
        }

        User user = userOpt.get();

        // Ellenőrizzük, hogy van-e beállított lejárat, és hogy még nem járt-e le a
        // token.
        if (user.getVerificationTokenExpiry() == null
                || user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            return false; // A token lejárt.
        }

        // Megjelöljük a felhasználót verifikáltnak, és töröljük a már felhasznált
        // tokent + lejáratot.
        user.setVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);

        // Módosított állapot mentése a MongoDB-be.
        userRepository.save(user);
        return true;
    }

    public void deleteUserById(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Érvénytelen felhasználói azonosító.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("A felhasználó nem található: " + userId));

        // Ha vannak külön kollekciók (pl. tranzakciók), itt érdemes előbb azokat
        // törölni:
        // transactionRepository.deleteAllByUserId(user.getId());

        userRepository.deleteById(user.getId());
    }
}