package hu.nagraggini.budget_tracker.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import hu.nagraggini.budget_tracker.service.CustomUserDetailsService;
import hu.nagraggini.budget_tracker.utils.JwtTokenUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// @Component: Spring bean-ként kezelhető szűrő.
// OncePerRequestFilter: garantálja, hogy a szűrő HTTP kérésenként pontosan egyszer fusson le.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final CustomUserDetailsService customUserDetailsService;

    // Konstruktor alapú függőséginjektálás.
    public JwtAuthenticationFilter(
            JwtTokenUtil jwtTokenUtil,
            CustomUserDetailsService customUserDetailsService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Kiolvassuk az "Authorization" HTTP fejlécet.
        String authHeader = request.getHeader("Authorization");

        // Csak akkor foglalkozunk Bearer tokennel, ha a fejléc létezik és "Bearer "
        // előtaggal kezdődik.
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Levágjuk a "Bearer " (7 karakter) előtagot, így megkapjuk a nyers JWT tokent.
            String token = authHeader.substring(7);

            // Csak akkor állítunk be hitelesítést, ha a token érvényes és még nincs
            // beállított Authentication a kontextusban.
            if (jwtTokenUtil.validateToken(token)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Kinyerjük az e-mail-címet a tokenből.
                String email = jwtTokenUtil.extractEmail(token);

                // Betöltjük a felhasználót (és szerepköreit / verifikált státuszát) a
                // CustomUserDetailsService segítségével.
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                // Ha a fiók engedélyezett (pl. verifikált), létrehozzuk a Spring Security
                // Authentication objektumát.
                if (userDetails.isEnabled() && jwtTokenUtil.isTokenValid(token, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

                    // Hozzárendeljük a kéréshez tartozó részleteket (pl. IP, session info).
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    // Behelyezzük a hitelesített felhasználót a SecurityContext-be.
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        // Továbbengedjük a kérést a szűrőlánc következő elemére.
        filterChain.doFilter(request, response);
    }
}