
package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import hu.nagraggini.budget_tracker.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

        private final CustomUserDetailsService customUserDetailsService;

        public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
                this.customUserDetailsService = customUserDetailsService;
        }

        @Bean
        public DaoAuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
                // customUserDetailsService: megkeresi a felhasználót MongoDB-ben.
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);

                // passwordEncoder: BCrypt segítségével ellenőrzi a jelszót.
                provider.setPasswordEncoder(passwordEncoder);

                // DaoAuthenticationProvider: összekapcsolja a két műveletet (felhasználó keresés és jelszó ellenőrzés.)
                return provider;
        }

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
        public SecurityFilterChain securityFilterChain(HttpSecurity http,
                        DaoAuthenticationProvider authenticationProvider)
                        throws Exception {

                                // Regisztrálja a providert a Spring Security számára, hogy hogyan csekkolja a bejelentkezési adatokat. 
                http.authenticationProvider(authenticationProvider);
                                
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
