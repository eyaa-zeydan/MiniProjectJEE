package ma.est.hotelatlas.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exception métier / de validation transportant les messages d'erreur par champ.
 */
public class ValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final Map<String, String> erreurs;

    public ValidationException(String message) {
        super(message);
        this.erreurs = Map.of("global", message);
    }

    public ValidationException(Map<String, String> erreurs) {
        super(erreurs.isEmpty() ? "Erreur de validation." : erreurs.values().iterator().next());
        this.erreurs = Collections.unmodifiableMap(new LinkedHashMap<>(erreurs));
    }

    public Map<String, String> getErreurs() {
        return erreurs;
    }
}
