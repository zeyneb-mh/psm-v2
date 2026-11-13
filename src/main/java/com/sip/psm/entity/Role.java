package com.sip.psm.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private ERole libelle;

    public Role() {}

    public Role(ERole libelle) {
        this.libelle = libelle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ERole getLibelle() { return libelle; }
    public void setLibelle(ERole libelle) { this.libelle = libelle; }
}
