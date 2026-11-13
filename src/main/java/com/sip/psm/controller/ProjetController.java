package com.sip.psm.controller;

import com.sip.psm.entity.Client;
import com.sip.psm.entity.Projet;
import com.sip.psm.repository.ClientRepository;
import com.sip.psm.repository.ProjetRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
public class ProjetController {

    private final ProjetRepository projetRepo;
    private final ClientRepository clientRepo;

    public ProjetController(ProjetRepository projetRepo, ClientRepository clientRepo) {
        this.projetRepo = projetRepo;
        this.clientRepo = clientRepo;
    }

    @GetMapping
    public List<Projet> getAll() {
        return projetRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Projet> getById(@PathVariable Long id) {
        return projetRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    public List<Projet> getByClient(@PathVariable Long clientId) {
        return projetRepo.findByClientId(clientId);
    }

    /** Corps attendu : { "libelle":"..", "budget":1000, "duree":3, "description":"..", "client":{"id":1} } */
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Projet projet) {
        projet.setId(null);
        Client client = resolveClient(projet);
        if (projet.getClient() != null && client == null) {
            return ResponseEntity.badRequest().body("Client introuvable");
        }
        projet.setClient(client);
        return ResponseEntity.ok(projetRepo.save(projet));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody Projet body) {
        return projetRepo.findById(id).<ResponseEntity<?>>map(p -> {
            Client client = resolveClient(body);
            if (body.getClient() != null && client == null) {
                return ResponseEntity.badRequest().body("Client introuvable");
            }
            p.setLibelle(body.getLibelle());
            p.setBudget(body.getBudget());
            p.setDuree(body.getDuree());
            p.setDescription(body.getDescription());
            p.setClient(client);
            return ResponseEntity.ok(projetRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!projetRepo.existsById(id)) return ResponseEntity.notFound().build();
        projetRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Client resolveClient(Projet p) {
        if (p.getClient() == null || p.getClient().getId() == null) return null;
        return clientRepo.findById(p.getClient().getId()).orElse(null);
    }
}
