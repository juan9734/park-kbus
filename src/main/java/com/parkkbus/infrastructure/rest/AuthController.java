package com.parkkbus.infrastructure.rest;

import com.parkkbus.infrastructure.security.JwtUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final String adminUser;
    private final String adminPasswordHash;

    public AuthController(
            JwtUtils jwtUtils,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin-user}") String adminUser,
            @Value("${app.security.admin-password-hash}") String adminPasswordHash
    ) {
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.adminUser = adminUser;
        this.adminPasswordHash = adminPasswordHash;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        boolean passwordValida;
        if (adminPasswordHash.startsWith("{noop}")) {
            passwordValida = adminPasswordHash.substring(6).equals(password);
        } else {
            passwordValida = passwordEncoder.matches(password, adminPasswordHash);
        }

        if (adminUser.equals(username) && passwordValida) {
            String token = jwtUtils.generarToken(username);
            return ResponseEntity.ok(Map.of("token", token));
        }

        return ResponseEntity.status(401).body("Credenciales incorrectas");
    }
}