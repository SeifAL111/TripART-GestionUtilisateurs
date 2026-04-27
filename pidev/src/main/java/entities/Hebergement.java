package entites;

public class Hebergement {
    private int idHebergement;
    private String nom;
    private String type;
    private String adresse;
    private double prixParNuit;
    private int capacite;
    private boolean disponibilite;
    private String description;
    private String services;
    private String imagePath;

    public Hebergement() {
    }

    public Hebergement(String nom, String type, String adresse, double prixParNuit,
                       int capacite, boolean disponibilite, String description, String services) {
        this.nom = nom;
        this.type = type;
        this.adresse = adresse;
        this.prixParNuit = prixParNuit;
        this.capacite = capacite;
        this.disponibilite = disponibilite;
        this.description = description;
        this.services = services;
    }

    public Hebergement(int idHebergement, String nom, String type, String adresse, double prixParNuit,
                       int capacite, boolean disponibilite, String description, String services) {
        this.idHebergement = idHebergement;
        this.nom = nom;
        this.type = type;
        this.adresse = adresse;
        this.prixParNuit = prixParNuit;
        this.capacite = capacite;
        this.disponibilite = disponibilite;
        this.description = description;
        this.services = services;
    }

    public int getIdHebergement() {
        return idHebergement;
    }

    public void setIdHebergement(int idHebergement) {
        this.idHebergement = idHebergement;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public double getPrixParNuit() {
        return prixParNuit;
    }

    public void setPrixParNuit(double prixParNuit) {
        this.prixParNuit = prixParNuit;
    }

    public int getCapacite() {
        return capacite;
    }

    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    public boolean isDisponibilite() {
        return disponibilite;
    }

    public void setDisponibilite(boolean disponibilite) {
        this.disponibilite = disponibilite;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getServices() {
        return services;
    }

    public void setServices(String services) {
        this.services = services;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "Hebergement{" +
                "idHebergement=" + idHebergement +
                ", nom='" + nom + '\'' +
                ", type='" + type + '\'' +
                ", adresse='" + adresse + '\'' +
                ", prixParNuit=" + prixParNuit +
                ", capacite=" + capacite +
                ", disponibilite=" + disponibilite +
                ", description='" + description + '\'' +
                ", services='" + services + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}