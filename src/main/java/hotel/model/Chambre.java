package hotel.model;

import java.util.List;

public class Chambre {

    public static final List<String> TYPES = List.of("Simple", "Double", "Suite", "Familiale");

    private Long id;
    private String numero;
    private String type = "Simple";
    private double prix;
    private boolean active = true;

    public Chambre() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}