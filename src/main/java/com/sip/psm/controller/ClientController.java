package com.sip.psm.controller;

import com.sip.psm.entity.Client;
import com.sip.psm.entity.StoredFile;
import com.sip.psm.repository.ClientRepository;
import com.sip.psm.service.FileValidator;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientRepository repo;

    public ClientController(ClientRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Client> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getById(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Client create(@Valid @RequestBody Client client) {
        client.setId(null);
        // le logo ne se donne que via POST /{id}/logo
        client.setLogoNom(null);
        client.setLogoType(null);
        client.setLogoFile(null);
        return repo.save(client);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> update(@PathVariable Long id, @Valid @RequestBody Client body) {
        return repo.findById(id).map(c -> {
            c.setNom(body.getNom());
            c.setTel(body.getTel());
            c.setEmail(body.getEmail());
            c.setAdresse(body.getAdresse());
            return ResponseEntity.ok(repo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Logo du client ----------

    /** Ajoute ou remplace le logo (multipart/form-data, champ "file"). */
    @PostMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Client> uploadLogo(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        byte[] data = FileValidator.imageBytes(file);
        return repo.findById(id).map(c -> {
            if (c.getLogoFile() != null) {
                c.getLogoFile().setData(data);
            } else {
                c.setLogoFile(new StoredFile(data));
            }
            c.setLogoNom(file.getOriginalFilename());
            c.setLogoType(file.getContentType());
            return ResponseEntity.ok(repo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Renvoie l'image du logo (404 si le client n'en a pas). */
    @GetMapping("/{id}/logo")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getLogo(@PathVariable Long id) {
        return repo.findById(id)
                .filter(c -> c.getLogoFile() != null)
                .map(c -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(c.getLogoType()))
                        .cacheControl(CacheControl.noCache())
                        .header("X-Content-Type-Options", "nosniff")
                        .body(c.getLogoFile().getData()))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/logo")
    @Transactional
    public ResponseEntity<Client> deleteLogo(@PathVariable Long id) {
        return repo.findById(id).map(c -> {
            c.setLogoFile(null);   // orphanRemoval supprime la ligne stored_files
            c.setLogoNom(null);
            c.setLogoType(null);
            return ResponseEntity.ok(repo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }
}
