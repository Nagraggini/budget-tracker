package hu.nagraggini.budget_tracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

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

    // VS Code-ban jobb klikk Source Action -> Generate Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email.trim().toLowerCase();
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPreferredCurrency() {
        return preferredCurrency;
    }

    public void setPreferredCurrency(String preferredCurrency) {
        this.preferredCurrency = preferredCurrency;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

}