package ma.est.hotelatlas.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilitaire de hachage et de vérification des mots de passe avec PBKDF2WithHmacSHA256.
 * Implémentation standard JDK sans dépendance externe.
 */
public final class MotDePasse {
    private static final int ITERATIONS = 65000;
    private static final int LONGUEUR_CLE = 256;

    private MotDePasse() {
    }

    /** Hache un mot de passe en clair avec un sel aléatoire. */
    public static String hacher(String motClair) {
        if (motClair == null || motClair.isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide.");
        }
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        byte[] empreinte = deriver(motClair, sel, ITERATIONS);
        return ITERATIONS + "$" + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(empreinte);
    }

    /** Vérifie si un mot de passe en clair correspond au hachage stocké. */
    public static boolean verifier(String motClair, String stocke) {
        if (motClair == null || stocke == null) {
            return false;
        }
        String[] parties = stocke.split("\\$");
        if (parties.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parties[0]);
            byte[] sel = Base64.getDecoder().decode(parties[1]);
            byte[] attendu = Base64.getDecoder().decode(parties[2]);
            byte[] calcule = deriver(motClair, sel, iterations);
            return MessageDigest.isEqual(attendu, calcule);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] deriver(String motClair, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motClair.toCharArray(), sel, iterations, LONGUEUR_CLE);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erreur de chiffrement du mot de passe", e);
        }
    }
}
