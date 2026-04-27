package entites;

import java.sql.Date;

public class ReservationHebergement {
    private int idResHeberg;
    private Date dateDebut;
    private Date dateFin;
    private int nbPersonnes;
    private double prixTotal;
    private String statut;
    private int idUser;
    private int idHebergement;

    public ReservationHebergement() {
    }

    public ReservationHebergement(Date dateDebut, Date dateFin, int nbPersonnes,
                                  double prixTotal, String statut, int idUser, int idHebergement) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbPersonnes = nbPersonnes;
        this.prixTotal = prixTotal;
        this.statut = statut;
        this.idUser = idUser;
        this.idHebergement = idHebergement;
    }

    public ReservationHebergement(int idResHeberg, Date dateDebut, Date dateFin, int nbPersonnes,
                                  double prixTotal, String statut, int idUser, int idHebergement) {
        this.idResHeberg = idResHeberg;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbPersonnes = nbPersonnes;
        this.prixTotal = prixTotal;
        this.statut = statut;
        this.idUser = idUser;
        this.idHebergement = idHebergement;
    }

    public int getIdResHeberg() { return idResHeberg; }
    public void setIdResHeberg(int idResHeberg) { this.idResHeberg = idResHeberg; }

    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }

    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }

    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }

    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public int getIdHebergement() { return idHebergement; }
    public void setIdHebergement(int idHebergement) { this.idHebergement = idHebergement; }

    @Override
    public String toString() {
        return "ReservationHebergement{" +
                "idResHeberg=" + idResHeberg +
                ", dateDebut=" + dateDebut +
                ", dateFin=" + dateFin +
                ", nbPersonnes=" + nbPersonnes +
                ", prixTotal=" + prixTotal +
                ", statut='" + statut + '\'' +
                ", idUser=" + idUser +
                ", idHebergement=" + idHebergement +
                '}';
    }
}