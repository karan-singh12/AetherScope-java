package com.observability.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class TokenService {

    public String generateAccessToken(String userId, String secret, String expiresIn, String email) {
        long durationMs = 24 * 60 * 60 * 1000L;
        if (expiresIn != null) {
            try {
                if (expiresIn.endsWith("d")) {
                    durationMs = Long.parseLong(expiresIn.replace("d", "")) * 24 * 60 * 60 * 1000L;
                } else if (expiresIn.endsWith("h")) {
                    durationMs = Long.parseLong(expiresIn.replace("h", "")) * 60 * 60 * 1000L;
                } else if (expiresIn.endsWith("m")) {
                    durationMs = Long.parseLong(expiresIn.replace("m", "")) * 60 * 1000L;
                } else if (expiresIn.endsWith("s")) {
                    durationMs = Long.parseLong(expiresIn.replace("s", "")) * 1000L;
                }
            } catch (NumberFormatException e) {
                // Keep default 1 day
            }
        }

        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("email", email)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + durationMs))
                .sign(algorithm);
    }

    public DecodedJWT verifyAccessToken(String token, String secret) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        JWTVerifier verifier = JWT.require(algorithm).build();
        return verifier.verify(token);
    }
}
