package entities;

public class Utilisateur {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String mdp;
    private String role;   // Nouveau
    private String langue; // Nouveau

    public Utilisateur() {}

    public Utilisateur(String nom, String prenom, String email, String mdp, String role, String langue) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.mdp = mdp;
        this.role = role;
        this.langue = langue;
    }

    public Utilisateur(int id, String nom, String prenom, String email, String mdp, String role, String langue) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.mdp = mdp;
        this.role = role;
        this.langue = langue;
    }

    // Getters et Setters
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

    @Override
    public String toString() {
        return "Utilisateur{" + "id=" + id + ", nom='" + nom + '\'' + ", email='" + email + '\'' + ", role='" + role + '\'' + '}';
    }
}