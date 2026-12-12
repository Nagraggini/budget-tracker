package hu.nagraggini.budget_tracker.utils;

import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// @Component: Spring bean-ként regisztrálja a JWT segédosztályt, hogy bárhol (pl. filterben, controllerben) injektálható legyen.
@Component
public class JwtTokenUtil {

    // Aláíráshoz és ellenőrzéshez használt titkos kulcs (HMAC).
    private final SecretKey secretKey;

    // A token alapértelmezett érvényességi ideje milliszekundumban (24 óra = 86 400
    // 000 ms).
    private static final long EXPIRATION_TIME = 86400000L;

    // A titkos kulcsot a konfigurációból (pl. application.properties / környezeti
    // változóból: jwt.secret) olvassuk be.
    public JwtTokenUtil(@Value("${jwt.secret}") String secret) {
        // Base64 dekódolás után létrehozzuk a megfelelő hosszúságú HMAC SecretKey
        // objektumot.
        this.secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    // Új JWT token generálása a felhasználó e-mail-címére ("subject").
    public String generateToken(String email) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(email) // A token tulajdonosának azonosítója (e-mail).
                .setIssuedAt(new Date(now)) // Kiállítás időpontja.
                .setExpiration(new Date(now + EXPIRATION_TIME)) // Lejárati időpont.
                .signWith(secretKey) // Digitális aláírás a titkos kulccsal.
                .compact(); // Kompakt (header.payload.signature) JWT stringgé alakítás.
    }

    // Ellenőrzi, hogy a JWT token szintaktikailag helyes, érvényes-e az aláírása,
    // és nem járt-e le.
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Érvénytelen, módosított vagy lejárt token esetén hamissal térünk vissza.
            return false;
        }
    }

    // Kinyeri a token "subject" mezőjéből a felhasználó e-mail-címét.
    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Összetett ellenőrzés: a token érvényes-e és a benne lévő e-mail egyezik-e a
    // várt e-maillel.
    public boolean isTokenValid(String token, String expectedEmail) {
        if (!validateToken(token)) {
            return false;
        }
        String tokenEmail = extractEmail(token);
        return tokenEmail != null && tokenEmail.equalsIgnoreCase(expectedEmail);
    }
}