package com.sip.psm.entity;

import jakarta.persistence.*;

/**
 * Contenu binaire d'un fichier (logo client, PDF projet) stocke en base.
 * Table separee : les listes (clients / projets) ne chargent jamais les octets.
 * Stockage en base = fonctionne aussi sur Render (disque ephemere) avec Aiven.
 */
@Entity
@Table(name = "stored_files")
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(columnDefinition = "LONGBLOB", nullable = false)
    private byte[] data;

    public StoredFile() {}
    public StoredFile(byte[] data) { this.data = data; }

    public Long getId() { return id; }
    public byte[] getData() { return data; }
    public void setData(byte[] data) { this.data = data; }
}
