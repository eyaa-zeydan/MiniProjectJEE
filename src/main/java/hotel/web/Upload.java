package hotel.web;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

/** Enregistrement d'une image envoyée par un formulaire (méthode du guide du Pr. Slimani). */
public final class Upload {

    private static final Map<String, String> TYPES = Map.of("image/png", ".png", "image/jpeg", ".jpg");

    private Upload() {}

    /** Enregistre l'image et renvoie son nouveau nom, ou null si aucun fichier n'a été choisi. */
    public static String enregistrerImage(Part part, Path dossier) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String extension = TYPES.get(part.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("Seules les images PNG et JPEG sont acceptées.");
        }
        String nom = UUID.randomUUID() + extension;            // jamais le nom choisi par l'utilisateur
        Files.createDirectories(dossier);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, dossier.resolve(nom));
        }
        return nom;
    }
}