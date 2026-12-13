package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import hu.nagraggini.budget_tracker.security.JwtAuthenticationFilter;
import hu.nagraggini.budget_tracker.service.CustomUserDetailsService;

// @Configuration: jelzi a Springnek, hogy ez az osztály bean-definíciókat és biztonsági konfigurációt tartalmaz.
@Configuration
public class SecurityConfig {

        private final CustomUserDetailsService customUserDetailsService;
        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        // Konstruktor alapú függőséginjektálás.
        public SecurityConfig(
                        CustomUserDetailsService customUserDetailsService,
                        JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.customUserDetailsService = customUserDetailsService;
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        // DaoAuthenticationProvider: összeköti a CustomUserDetailsService-t
        // (felhasználó betöltés)
        // és a PasswordEncoder-t (BCrypt jelszó-összehasonlítás).
        @Bean
        public DaoAuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
                provider.setPasswordEncoder(passwordEncoder);
                return provider;
        }

        // AuthenticationManager bean: később a bejelentkezési végpontoknál (pl.
        // /api/auth/login) is használható.
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        // PasswordEncoder bean: BCrypt alapú jelszó-hash-elést biztosít az egész
        // alkalmazásban.
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        // SecurityFilterChain: felépíti a HTTP kéréseket védő szűrőláncot és az
        // útvonal-hozzáférési szabályokat.
        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        DaoAuthenticationProvider authenticationProvider) throws Exception {

                // Regisztráljuk a saját DaoAuthenticationProvider-t.
                http.authenticationProvider(authenticationProvider);

                // Útvonal-szintű jogosultsági szabályok beállítása.
                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/**",
                                                "/req/signup/verify",
                                                "/req/reset-password",
                                                "/css/**",
                                                "/js/**",
                                                "/login",
                                                "/register",
                                                "/database-status")
                                .permitAll() // Ezek a végpontok hitelesítés nélkül is elérhetők.
                                .anyRequest().authenticated()) // Minden más kéréshez érvényes hitelesítés szükséges.

                                // Böngészős űrlapos bejelentkezés konfigurációja.
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .usernameParameter("email")
                                                .failureUrl("/login?error")
                                                .permitAll())

                                // A JwtAuthenticationFilter-t a UsernamePasswordAuthenticationFilter elé
                                // helyezzük,
                                // hogy a Bearer token alapján beállított SecurityContext már a standard auth
                                // szűrők előtt rendelkezésre álljon.
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                // Session és authentication lezárása, és sütik törlése.
                http.logout(logout -> logout
                                .logoutUrl("/logout")
                                .invalidateHttpSession(true)
                                .clearAuthentication(true)
                                .deleteCookies("JSESSIONID")
                                .logoutSuccessUrl("/login?logout"));

                return http.build();
        }
}