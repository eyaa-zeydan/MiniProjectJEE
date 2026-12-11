package ma.est.hotelatlas.modele;

/**
 * Représente une catégorie de chambre (Simple, Double, Suite, Familiale).
 */
public class TypeChambre {
    private int id;
    private String libelle;
    private String description;

    public TypeChambre() {
    }

    public TypeChambre(int id, String libelle, String description) {
        this.id = id;
        this.libelle = libelle;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
