
package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

        // A Spring számára létrehoz egy kezelendő objektumot.
        @Bean
        // PasswordEncoder: egy interfész, amely meghatározza a jelszókezelés
        // műveleteit.
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
                // A Spring ezután automatikusan be tudja injektálni a PasswordEncoder
                // objektumot a UserService osztályba.
        }

        @Bean
        // A Spring Security szűrőkön (filtereken) keresztül engedi át a beérkező HTTP
        // kéréseket. Ez a metódus rakja össze ezt a szűrőláncot.
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/register",
                                                "/api/auth/csrf",
                                                "/css/**",
                                                "/js/**",
                                                "/login",
                                                "/register")
                                // A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A
                                // regisztrációhoz ez szükséges.
                                .permitAll()
                                // Minden más végpont csak hitelesített felhasználó számára érhető el.
                                .anyRequest().authenticated())

                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .usernameParameter("email")
                                                .failureUrl("/login?error")
                                                .permitAll());

                return http.build();
        }
}
