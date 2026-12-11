package ma.est.hotelatlas.web.commande;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Utilitaires de conversion sécurisée des paramètres de requête HTTP.
 */
public final class RequeteUtil {
    private RequeteUtil() {
    }

    public static Integer lireInt(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal lireDecimal(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate lireDate(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
