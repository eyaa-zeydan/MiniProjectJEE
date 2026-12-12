package ma.est.hotelatlas.modele;

import java.math.BigDecimal;

/**
 * Représente un service complémentaire proposé par l'Hôtel ATLAS.
 */
public class ServiceHotel {
    private int id;
    private String nom;
    private String description;
    private BigDecimal prix;
    private String imageUrl;

    public ServiceHotel() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
