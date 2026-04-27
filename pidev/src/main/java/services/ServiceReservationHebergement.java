package services;

import entites.ReservationHebergement;
import tools.Mydb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceReservationHebergement implements IService<ReservationHebergement> {
    private Connection connection;

    public ServiceReservationHebergement() {
        connection = new Mydb().getConnection();
    }

    @Override
    public void ajouter(ReservationHebergement r) throws SQLException {
        String req = "INSERT INTO reservation_hebergement(date_debut, date_fin, nb_personnes, prix_total, statut, id_user, id_hebergement) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setDate(1, r.getDateDebut());
        ps.setDate(2, r.getDateFin());
        ps.setInt(3, r.getNbPersonnes());
        ps.setDouble(4, r.getPrixTotal());
        ps.setString(5, r.getStatut());
        ps.setInt(6, r.getIdUser());
        ps.setInt(7, r.getIdHebergement());
        ps.executeUpdate();
    }

    @Override
    public void modifier(ReservationHebergement r) throws SQLException {
        String req = "UPDATE reservation_hebergement SET date_debut=?, date_fin=?, nb_personnes=?, prix_total=?, statut=?, id_user=?, id_hebergement=? WHERE id_res_heberg=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setDate(1, r.getDateDebut());
        ps.setDate(2, r.getDateFin());
        ps.setInt(3, r.getNbPersonnes());
        ps.setDouble(4, r.getPrixTotal());
        ps.setString(5, r.getStatut());
        ps.setInt(6, r.getIdUser());
        ps.setInt(7, r.getIdHebergement());
        ps.setInt(8, r.getIdResHeberg());
        ps.executeUpdate();
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM reservation_hebergement WHERE id_res_heberg=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    @Override
    public List<ReservationHebergement> recuperer() throws SQLException {
        List<ReservationHebergement> list = new ArrayList<>();
        String req = "SELECT * FROM reservation_hebergement";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);

        while (rs.next()) {
            ReservationHebergement r = new ReservationHebergement(
                    rs.getInt("id_res_heberg"),
                    rs.getDate("date_debut"),
                    rs.getDate("date_fin"),
                    rs.getInt("nb_personnes"),
                    rs.getDouble("prix_total"),
                    rs.getString("statut"),
                    rs.getInt("id_user"),
                    rs.getInt("id_hebergement")
            );
            list.add(r);
        }

        return list;
    }
}