package com.sip.psm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;
    private String tel;
    private String email;
    private String adresse;

    // One-to-Many : un client a plusieurs projets
    @JsonIgnore
    @OneToMany(mappedBy = "client", cascade = CascadeType.REMOVE)
    private List<Projet> projets = new ArrayList<>();

    // Logo : metadonnees dans la table clients, octets dans stored_files (charge a la demande)
    private String logoNom;
    private String logoType;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "logo_file_id")
    private StoredFile logoFile;

    public Client() {}

    /** Expose au front : "ce client a-t-il un logo ?" */
    @JsonProperty("hasLogo")
    public boolean hasLogo() { return logoNom != null; }

    public String getLogoNom() { return logoNom; }
    public void setLogoNom(String logoNom) { this.logoNom = logoNom; }
    public String getLogoType() { return logoType; }
    public void setLogoType(String logoType) { this.logoType = logoType; }
    public StoredFile getLogoFile() { return logoFile; }
    public void setLogoFile(StoredFile logoFile) { this.logoFile = logoFile; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public List<Projet> getProjets() { return projets; }
    public void setProjets(List<Projet> projets) { this.projets = projets; }
}
