package hotel.service;

/** Erreur "métier" : le message est affiché tel quel à l'administrateur. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}