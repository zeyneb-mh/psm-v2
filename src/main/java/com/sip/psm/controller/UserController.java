package com.sip.psm.controller;

import com.sip.psm.entity.ERole;
import com.sip.psm.entity.User;
import com.sip.psm.repository.RoleRepository;
import com.sip.psm.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Gestion des utilisateurs : reserve a l'ADMIN (voir SecurityConfig). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public UserController(UserRepository userRepo, RoleRepository roleRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    @GetMapping
    public List<User> getAll() {
        return userRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return userRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /** Modifie les infos et/ou les roles. Corps : { "nom":"..", "prenom":"..", "tel":"..", "roles":["ADMIN"] } */
    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody UserUpdate body) {
        return userRepo.findById(id).map(u -> {
            if (body.nom() != null) u.setNom(body.nom());
            if (body.prenom() != null) u.setPrenom(body.prenom());
            if (body.tel() != null) u.setTel(body.tel());
            if (body.password() != null && !body.password().isBlank()) {
                u.setPassword(encoder.encode(body.password()));
            }
            if (body.roles() != null && !body.roles().isEmpty()) {
                Set<com.sip.psm.entity.Role> roles = new HashSet<>();
                for (String r : body.roles()) {
                    roleRepo.findByLibelle(ERole.valueOf(r)).ifPresent(roles::add);
                }
                u.setRoles(roles);
            }
            return ResponseEntity.ok(userRepo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!userRepo.existsById(id)) return ResponseEntity.notFound().build();
        userRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record UserUpdate(String nom, String prenom, String tel, String password, List<String> roles) {}
}
