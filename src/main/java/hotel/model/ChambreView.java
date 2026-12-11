package hotel.model;

public class ChambreView {
    private final Chambre chambre;
    private final String etat; // DISPONIBLE, OCCUPEE ou DESACTIVEE

    public ChambreView(Chambre chambre, String etat) {
        this.chambre = chambre;
        this.etat = etat;
    }

    public Long getId() { return chambre.getId(); }
    public String getNumero() { return chambre.getNumero(); }
    public String getType() { return chambre.getType(); }
    public double getPrix() { return chambre.getPrix(); }
    public boolean isActive() { return chambre.isActive(); }
    public String getEtat() { return etat; }

    public String getEtatLibelle() {
        return switch (etat) {
            case "OCCUPEE" -> "Occupée";
            case "DESACTIVEE" -> "Désactivée";
            default -> "Disponible";
        };
    }
}