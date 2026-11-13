package com.sip.psm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "projets")
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String libelle;
    private Double budget;
    private Integer duree;

    @Column(length = 1000)
    private String description;

    // Many-to-One : colonne id_client
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_client")
    @JsonIgnoreProperties("projets")
    private Client client;

    // PDF : metadonnees dans la table projets, octets dans stored_files (charge a la demande)
    private String pdfNom;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pdf_file_id")
    private StoredFile pdfFile;

    public Projet() {}

    /** Expose au front : "ce projet a-t-il un PDF ?" */
    @JsonProperty("hasPdf")
    public boolean hasPdf() { return pdfNom != null; }

    public String getPdfNom() { return pdfNom; }
    public void setPdfNom(String pdfNom) { this.pdfNom = pdfNom; }
    public StoredFile getPdfFile() { return pdfFile; }
    public void setPdfFile(StoredFile pdfFile) { this.pdfFile = pdfFile; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }
    public Integer getDuree() { return duree; }
    public void setDuree(Integer duree) { this.duree = duree; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
}
