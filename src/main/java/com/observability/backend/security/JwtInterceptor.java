package com.observability.backend.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.observability.backend.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.time.Instant;
import java.util.UUID;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final String jwtSecret;

    public JwtInterceptor(TokenService tokenService, @Value("${jwt.secret}") String jwtSecret) {
        this.tokenService = tokenService;
        this.jwtSecret = jwtSecret;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendUnauthorized(response);
            return false;
        }

        String token = authHeader.substring(7).trim();
        try {
            DecodedJWT decoded = tokenService.verifyAccessToken(token, jwtSecret);
            String userId = decoded.getClaim("userId").asString();
            String email = decoded.getClaim("email").asString();

            if (userId == null || userId.isEmpty()) {
                sendUnauthorized(response);
                return false;
            }

            request.setAttribute("userId", userId);
            request.setAttribute("email", email);
            return true;
        } catch (Exception e) {
            sendUnauthorized(response);
            return false;
        }
    }

    private void sendUnauthorized(HttpServletResponse response) throws Exception {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        ApiResponse<Void> apiRes = ApiResponse.<Void>builder()
                .success(false)
                .statusCode(401)
                .message("Unauthorized")
                .meta(ApiResponse.Meta.builder()
                        .requestId(UUID.randomUUID().toString())
                        .version("1.0.0")
                        .build())
                .timestamp(Instant.now().toString())
                .build();
                
        response.getWriter().write(new ObjectMapper().writeValueAsString(apiRes));
    }
}
