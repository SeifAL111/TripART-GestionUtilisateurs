package entities;

public class Utilisateur {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String mdp;
    private String role;
    private String langue;
    private String statut;
    private String photoUrl;
    private String derniere_localisation;
    private String telephone;

    public Utilisateur() {}

    public Utilisateur(String nom, String prenom, String email, String mdp, String role, String langue, String statut, String photoUrl, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.mdp = mdp;
        this.role = role;
        this.langue = langue;
        this.statut = statut;
        this.photoUrl = photoUrl;
        this.telephone = telephone;
        this.derniere_localisation = "Non définie";
    }

    public Utilisateur(int id, String nom, String prenom, String email, String mdp, String role, String langue, String statut, String photoUrl, String derniere_localisation, String telephone) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.mdp = mdp;
        this.role = role;
        this.langue = langue;
        this.statut = statut;
        this.photoUrl = photoUrl;
        this.derniere_localisation = derniere_localisation;
        this.telephone = telephone;
    }

    public Utilisateur(int id, String nom, String prenom, String email, String mdp, String role, String langue, String statut, String photoUrl, String derniere_localisation) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.mdp = mdp;
        this.role = role;
        this.langue = langue;
        this.statut = statut;
        this.photoUrl = photoUrl;
        this.derniere_localisation = derniere_localisation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMdp() { return mdp; }
    public void setMdp(String mdp) { this.mdp = mdp; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getDerniere_localisation() { return derniere_localisation; }
    public void setDerniere_localisation(String derniere_localisation) { this.derniere_localisation = derniere_localisation; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    @Override
    public String toString() {
        return "Utilisateur{" + "id=" + id + ", nom='" + nom + '\'' + ", email='" + email + '\'' + ", tel='" + telephone + '\'' + '}';
    }
}