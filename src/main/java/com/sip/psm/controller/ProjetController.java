package com.sip.psm.controller;

import com.sip.psm.entity.Client;
import com.sip.psm.entity.Projet;
import com.sip.psm.entity.StoredFile;
import com.sip.psm.repository.ClientRepository;
import com.sip.psm.repository.ProjetRepository;
import com.sip.psm.service.FileValidator;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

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
        // le PDF ne se donne que via POST /{id}/pdf
        projet.setPdfNom(null);
        projet.setPdfFile(null);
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

    // ---------- PDF du projet ----------

    /** Ajoute ou remplace le PDF (multipart/form-data, champ "file"). */
    @PostMapping(value = "/{id}/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Projet> uploadPdf(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        byte[] data = FileValidator.pdfBytes(file);
        return projetRepo.findById(id).map(p -> {
            if (p.getPdfFile() != null) {
                p.getPdfFile().setData(data);
            } else {
                p.setPdfFile(new StoredFile(data));
            }
            p.setPdfNom(file.getOriginalFilename());
            return ResponseEntity.ok(projetRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Renvoie le PDF (affichage dans le navigateur ; ?download=true pour le telecharger). */
    @GetMapping("/{id}/pdf")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getPdf(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean download) {
        return projetRepo.findById(id)
                .filter(p -> p.getPdfFile() != null)
                .map(p -> {
                    String name = p.getPdfNom() != null ? p.getPdfNom() : "projet-" + id + ".pdf";
                    ContentDisposition cd = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                            .filename(name, StandardCharsets.UTF_8).build();
                    return ResponseEntity.ok()
                            .contentType(MediaType.APPLICATION_PDF)
                            .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
                            .header("X-Content-Type-Options", "nosniff")
                            .cacheControl(CacheControl.noCache())
                            .body(p.getPdfFile().getData());
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/pdf")
    @Transactional
    public ResponseEntity<Projet> deletePdf(@PathVariable Long id) {
        return projetRepo.findById(id).map(p -> {
            p.setPdfFile(null);   // orphanRemoval supprime la ligne stored_files
            p.setPdfNom(null);
            return ResponseEntity.ok(projetRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    private Client resolveClient(Projet p) {
        if (p.getClient() == null || p.getClient().getId() == null) return null;
        return clientRepo.findById(p.getClient().getId()).orElse(null);
    }
}
