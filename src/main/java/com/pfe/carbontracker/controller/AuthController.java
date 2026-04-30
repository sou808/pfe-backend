package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.*;
import com.pfe.carbontracker.model.User;
import com.pfe.carbontracker.repository.UserRepository;
import com.pfe.carbontracker.security.JwtService;
import com.pfe.carbontracker.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          UserService userService,
                          JwtService jwtService,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User user = userService.register(req);
            List<String> roles = List.of(user.getRole());
            String token = jwtService.generateToken(user.getEmailContact(), roles);
            return ResponseEntity.ok(new AuthResponse(token));
        } catch (RuntimeException e) {
            // Email déjà utilisé ou validation échouée → 400
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Erreur inattendue → 500
            return ResponseEntity.internalServerError()
                    .body("Erreur serveur : " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            User user = userRepository.findByEmailContact(req.getEmail())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                return ResponseEntity.status(401).body("Mot de passe incorrect");
            }

            String token = jwtService.generateToken(
                    user.getEmailContact(),
                    List.of(user.getRole())
            );

            return ResponseEntity.ok(new AuthResponse(token));

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur serveur : " + e.getMessage());
        }
    }
}