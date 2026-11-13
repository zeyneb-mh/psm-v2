package com.sip.psm.controller;

import com.sip.psm.dto.AuthDtos.*;
import com.sip.psm.entity.ERole;
import com.sip.psm.entity.User;
import com.sip.psm.repository.RoleRepository;
import com.sip.psm.repository.UserRepository;
import com.sip.psm.security.JwtUtil;
import com.sip.psm.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Value("${app.admin.email}")
    private String adminEmail;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository,
                          RoleRepository roleRepository, PasswordEncoder encoder,
                          JwtUtil jwtUtil, EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Cet email est deja utilise"));
        }

        User user = new User();
        user.setEmail(req.email());
        user.setPassword(encoder.encode(req.password()));
        user.setNom(req.nom());
        user.setPrenom(req.prenom());
        user.setTel(req.tel());
        // Toute nouvelle inscription = COLLABORATEUR (l'admin peut changer le role ensuite)
        user.setRoles(Set.of(roleRepository.findByLibelle(ERole.COLLABORATEUR).orElseThrow()));
        userRepository.save(user);

        // Email vers l'admin apres chaque inscription
        emailService.send(adminEmail,
                "Nouvelle inscription sur PSM",
                "Un nouvel utilisateur s'est inscrit :\n\n"
                        + "Nom : " + req.nom() + " " + req.prenom() + "\n"
                        + "Email : " + req.email() + "\n"
                        + "Tel : " + req.tel());

        return ResponseEntity.ok(new MessageResponse("Inscription reussie"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));

        User user = userRepository.findByEmail(req.email()).orElseThrow();
        String token = jwtUtil.generateToken(user.getEmail());

        return ResponseEntity.ok(new AuthResponse(
                token, "Bearer", user.getId(), user.getEmail(), user.getNom(), user.getPrenom(),
                user.getRoles().stream().map(r -> r.getLibelle().name()).toList()));
    }
}
