
package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Konfigurációs osztályt jelöl.
@Configuration
public class SecurityConfig {

    // A Spring számára létrehoz egy kezelendő objektumot.
    @Bean
    // PasswordEncoder: egy interfész, amely meghatározza a jelszókezelés
    // műveleteit.
    public PasswordEncoder passwordEncoder() {
        // BCryptPasswordEncoder: ennek egy konkrét megvalósítása.
        return new BCryptPasswordEncoder();
        // A Spring ezután automatikusan be tudja injektálni a PasswordEncoder
        // objektumot a UserService osztályba.
    }
}
