package com.sip.psm.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

/** Controles communs aux uploads (taille, type reel du contenu). */
public final class FileValidator {

    public static final long MAX_LOGO = 2L * 1024 * 1024;   // 2 Mo
    public static final long MAX_PDF = 10L * 1024 * 1024;   // 10 Mo

    private static final Set<String> IMAGE_TYPES = Set.of("image/png", "image/jpeg", "image/gif", "image/webp");

    private FileValidator() {}

    /** Verifie que le fichier est une image (png, jpg, gif, webp) de 2 Mo max et renvoie ses octets. */
    public static byte[] imageBytes(MultipartFile f) throws IOException {
        check(f, MAX_LOGO, "Le logo");
        byte[] b = f.getBytes();
        String type = f.getContentType();
        if (type == null || !IMAGE_TYPES.contains(type) || !looksLikeImage(b)) {
            throw new IllegalArgumentException("Le logo doit etre une image PNG, JPG, GIF ou WEBP");
        }
        return b;
    }

    /** Verifie que le fichier est un vrai PDF de 10 Mo max et renvoie ses octets. */
    public static byte[] pdfBytes(MultipartFile f) throws IOException {
        check(f, MAX_PDF, "Le PDF");
        byte[] b = f.getBytes();
        boolean magic = b.length > 4 && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F';
        if (!magic) {
            throw new IllegalArgumentException("Le fichier doit etre un PDF");
        }
        return b;
    }

    private static void check(MultipartFile f, long max, String label) {
        if (f == null || f.isEmpty()) {
            throw new IllegalArgumentException("Aucun fichier recu");
        }
        if (f.getSize() > max) {
            throw new IllegalArgumentException(label + " depasse " + (max / 1024 / 1024) + " Mo");
        }
    }

    private static boolean looksLikeImage(byte[] b) {
        if (b.length < 12) return false;
        int b0 = b[0] & 0xFF, b1 = b[1] & 0xFF, b2 = b[2] & 0xFF, b3 = b[3] & 0xFF;
        boolean png = b0 == 0x89 && b1 == 'P' && b2 == 'N' && b3 == 'G';
        boolean jpg = b0 == 0xFF && b1 == 0xD8;
        boolean gif = b0 == 'G' && b1 == 'I' && b2 == 'F';
        boolean webp = b0 == 'R' && b1 == 'I' && b2 == 'F' && b3 == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
        return png || jpg || gif || webp;
    }
}
