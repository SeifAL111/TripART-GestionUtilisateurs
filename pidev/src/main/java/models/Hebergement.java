package models;

import java.time.LocalDate;
import java.util.Objects;

public class Hebergement {
    private int id;
    private String nom;
    private String description;
    private String type;
    private double prix;
    private String adresse;
    private String latitude;
    private String longitude;
    private int capacite;
    private boolean disponible;
    private boolean favori;
    private LocalDate dateAjout;
    private String image;

    public Hebergement() {}

    public Hebergement(int id, String nom, String description, String type, double prix, 
                      String adresse, String latitude, String longitude, int capacite, 
                      boolean disponible, boolean favori, LocalDate dateAjout, String image) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.type = type;
        this.prix = prix;
        this.adresse = adresse;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacite = capacite;
        this.disponible = disponible;
        this.favori = favori;
        this.dateAjout = dateAjout;
        this.image = image;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getLatitude() { return latitude; }
    public void setLatitude(String latitude) { this.latitude = latitude; }

    public String getLongitude() { return longitude; }
    public void setLongitude(String longitude) { this.longitude = longitude; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public boolean isFavori() { return favori; }
    public void setFavori(boolean favori) { this.favori = favori; }

    public LocalDate getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDate dateAjout) { this.dateAjout = dateAjout; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    @Override
    public String toString() {
        return nom + " (" + type + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Hebergement that = (Hebergement) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
