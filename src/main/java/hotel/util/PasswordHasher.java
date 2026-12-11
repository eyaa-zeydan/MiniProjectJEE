package hotel.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hachage des mots de passe (PBKDF2 + sel aléatoire), sans bibliothèque externe.
 * Format stocké : pbkdf2$itérations$sel$hash  (tout en texte).
 * La page de connexion doit utiliser verifier(...) : on ne compare jamais deux mots de passe en clair.
 */
public final class PasswordHasher {

    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {}

    public static String hash(String motDePasse) {
        byte[] sel = new byte[SALT_BYTES];
        RANDOM.nextBytes(sel);
        byte[] hash = pbkdf2(motDePasse.toCharArray(), sel, ITERATIONS);
        return "pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) return false;
        String[] p = stocke.split("\\$");
        int offset;
        if (p.length == 4 && p[0].equals("pbkdf2")) {
            offset = 1;
        } else if (p.length == 3) {
            offset = 0;
        } else {
            return false;
        }
        try {
            int iterations = Integer.parseInt(p[offset]);
            byte[] sel = Base64.getDecoder().decode(p[offset + 1]);
            byte[] attendu = Base64.getDecoder().decode(p[offset + 2]);
            byte[] calcule = pbkdf2(motDePasse.toCharArray(), sel, iterations);
            return MessageDigest.isEqual(attendu, calcule);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] motDePasse, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse, sel, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hachage impossible", e);
        }
    }
}