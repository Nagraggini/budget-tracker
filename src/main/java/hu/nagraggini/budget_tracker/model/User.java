package hu.nagraggini.budget_tracker.model;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// A dokumentumokat a MongoDB "users" collectionjében tároljuk.
@Document(collection = "users")
public class User {

    @Id // Egyedi dokumentum-azonosító.
    private String id;

    @Indexed(unique = true) // Egyedi index az email mezőn az adatbázis-szintű egyediséghez.
    private String email;

    // BCrypt hash formátumban tárolt jelszó.
    private String passwordHash;

    private String role;
    private String preferredCurrency;
    private String theme;

    // Email-verifikációhoz szükséges mezők.
    private String verificationToken;
    private boolean verified;
    private LocalDateTime verificationTokenExpiry;

    // Elfelejtett jelszó / reset flow-hoz előkészített mezők.
    private String resetToken;
    private LocalDateTime resetTokenExpiry;

    public User() {
    }

    public User(String email, String passwordHash, String role, String preferredCurrency, String theme) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.preferredCurrency = preferredCurrency;
        this.theme = theme;
        this.verified = false; // Új felhasználó alapértelmezetten még nem verifikált.
    }

    public boolean canLogin() {
        // Ha az email meg van erősítve, bármikor engedélyezett a belépés.
        if (Boolean.TRUE.equals(this.verified)) {
            return true;
        }

        // Megerősítés nélkül csak a 24 órás lejárat (verificationTokenExpiry) előtt
        // engedélyezett
        if (this.verificationTokenExpiry == null) {
            return false;
        }

        return LocalDateTime.now().isBefore(this.verificationTokenExpiry);
    }
}