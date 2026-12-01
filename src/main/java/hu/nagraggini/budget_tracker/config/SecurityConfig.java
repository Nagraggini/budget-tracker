
package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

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

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/register",
                                                "/api/auth/csrf",
                                                "/css/**",
                                                "/js/**",
                                                "/login")
                                // A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A
                                // regisztrációhoz ez szükséges.
                                .permitAll()
                                // Minden más végpont csak hitelesített felhasználó számára érhető el.
                                .anyRequest().authenticated())
                                // formLogin: Bekapcsolja a Spring Security alapértelmezett bejelentkezési
                                // oldalát. Később
                                // ezt saját Thymeleaf login oldallal váltjuk le.
                                .formLogin(Customizer.withDefaults());

                return http.build();
        }

}
