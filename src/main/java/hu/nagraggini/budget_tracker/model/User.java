package hu.nagraggini.budget_tracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
// MongoDB-ben a dokumentumokat a users nevű collectionben tároljuk.
@Document(collection = "users")
public class User {

    @Id // Egyedi azonosító.
    private String id;

    @Indexed(unique = true) // Az email egyediségének biztosítása.
    private String email;
    // BCryptet-el fogjuk hash-elni.
    private String passwordHash;
    private String role;
    private String preferredCurrency;
    private String theme;

    private String verificationToken;
    private boolean isVerified;

    private String resetToken;

    // Konstruktorok
    public User() {
    }

    public User(String email, String passwordHash, String role, String preferredCurrency, String theme) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.preferredCurrency = preferredCurrency;
        this.theme = theme;
    }

}