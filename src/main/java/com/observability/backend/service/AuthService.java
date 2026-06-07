package com.observability.backend.service;

import com.observability.backend.entity.User;
import com.observability.backend.repository.UserRepository;
import com.observability.backend.security.TokenService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final String jwtSecret;
    private final String jwtExpiresIn;

    public AuthService(UserRepository userRepository, TokenService tokenService,
                       @Value("${jwt.secret}") String jwtSecret,
                       @Value("${jwt.expires-in}") String jwtExpiresIn) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.jwtSecret = jwtSecret;
        this.jwtExpiresIn = jwtExpiresIn;
    }

    public Map<String, Object> signUp(String name, String email, String password) throws Exception {
        String normalizedEmail = email.toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new Exception("Email already exists");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        
        User user = new User();
        user.setName((name != null && !name.trim().isEmpty()) ? name.trim() : "User");
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordHash);

        User savedUser = userRepository.save(user);

        String token = tokenService.generateAccessToken(savedUser.getId(), jwtSecret, jwtExpiresIn, savedUser.getEmail());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", savedUser.getId());
        userMap.put("email", savedUser.getEmail());
        result.put("user", userMap);

        return result;
    }

    public Map<String, Object> login(String email, String password) throws Exception {
        String normalizedEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new Exception("Invalid login credentials"));

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new Exception("Invalid login credentials");
        }

        String token = tokenService.generateAccessToken(user.getId(), jwtSecret, jwtExpiresIn, user.getEmail());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("email", user.getEmail());
        result.put("user", userMap);

        return result;
    }
}
