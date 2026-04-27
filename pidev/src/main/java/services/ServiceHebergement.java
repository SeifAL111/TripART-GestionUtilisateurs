package services;

import entites.Hebergement;
import tools.Mydb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceHebergement implements IService<Hebergement> {

    private final Connection connection;

    public ServiceHebergement() {
        connection = new Mydb().getConnection();
    }

    @Override
    public void ajouter(Hebergement h) throws SQLException {
        String req = "INSERT INTO hebergement " +
                "(nom, type, adresse, prix_par_nuit, capacite, disponibilite, description, services, image_path) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, h.getNom());
        ps.setString(2, h.getType());
        ps.setString(3, h.getAdresse());
        ps.setDouble(4, h.getPrixParNuit());
        ps.setInt(5, h.getCapacite());
        ps.setBoolean(6, h.isDisponibilite());
        ps.setString(7, h.getDescription());
        ps.setString(8, h.getServices());
        ps.setString(9, h.getImagePath());

        ps.executeUpdate();
    }

    @Override
    public void modifier(Hebergement h) throws SQLException {
        String req = "UPDATE hebergement SET " +
                "nom=?, type=?, adresse=?, prix_par_nuit=?, capacite=?, disponibilite=?, description=?, services=?, image_path=? " +
                "WHERE id_hebergement=?";

        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, h.getNom());
        ps.setString(2, h.getType());
        ps.setString(3, h.getAdresse());
        ps.setDouble(4, h.getPrixParNuit());
        ps.setInt(5, h.getCapacite());
        ps.setBoolean(6, h.isDisponibilite());
        ps.setString(7, h.getDescription());
        ps.setString(8, h.getServices());
        ps.setString(9, h.getImagePath());
        ps.setInt(10, h.getIdHebergement());

        ps.executeUpdate();
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM hebergement WHERE id_hebergement=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    @Override
    public List<Hebergement> recuperer() throws SQLException {
        List<Hebergement> list = new ArrayList<>();
        String req = "SELECT * FROM hebergement";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);

        while (rs.next()) {
            Hebergement h = new Hebergement();
            h.setIdHebergement(rs.getInt("id_hebergement"));
            h.setNom(rs.getString("nom"));
            h.setType(rs.getString("type"));
            h.setAdresse(rs.getString("adresse"));
            h.setPrixParNuit(rs.getDouble("prix_par_nuit"));
            h.setCapacite(rs.getInt("capacite"));
            h.setDisponibilite(rs.getBoolean("disponibilite"));
            h.setDescription(rs.getString("description"));
            h.setServices(rs.getString("services"));
            h.setImagePath(rs.getString("image_path"));
            list.add(h);
        }

        return list;
    }
}