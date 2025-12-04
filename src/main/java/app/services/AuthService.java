package app.services;

import app.dto.LoginRequestDTO;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import io.javalin.http.Context;

import java.util.Date;
import java.util.Map;

public class AuthService {

    // For real use, put this in env/config
    private static final String SECRET = "very-secret-key-change-me";
    private static final String ISSUER = "item-api";
    private static final long EXPIRATION_MS = 1000L * 60 * 60; // 1 hour

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public AuthService() {
        this.algorithm = Algorithm.HMAC256(SECRET);
        this.verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();
    }

    // Very simple, hardcoded user store:
    // username: admin, password: admin, role: ADMIN
    public String loginAndGetToken(LoginRequestDTO login) {
        if (login == null ||
                login.getUsername() == null ||
                login.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        if (!login.getUsername().equals("admin") || !login.getPassword().equals("admin")) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        Date now = new Date();
        Date expires = new Date(now.getTime() + EXPIRATION_MS);

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(login.getUsername())
                .withClaim("role", "ADMIN")
                .withIssuedAt(now)
                .withExpiresAt(expires)
                .sign(algorithm);
    }

    /**
     * Ensure the request has a valid JWT with role=ADMIN.
     * Returns true if ok. If not, sets 401 status and error JSON and returns false.
     */
    public boolean ensureAdmin(Context ctx) {
        String authHeader = ctx.header("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            ctx.status(401).json(Map.of("message", "Missing or invalid Authorization header"));
            return false;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        try {
            var decoded = verifier.verify(token);
            String role = decoded.getClaim("role").asString();
            if (!"ADMIN".equals(role)) {
                ctx.status(401).json(Map.of("message", "Admin role required"));
                return false;
            }
            return true;
        } catch (JWTVerificationException e) {
            ctx.status(401).json(Map.of("message", "Invalid or expired token"));
            return false;
        }
    }
}
