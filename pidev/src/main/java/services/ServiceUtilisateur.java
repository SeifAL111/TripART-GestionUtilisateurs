package services;

import entities.Utilisateur;
import tools.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceUtilisateur {

    public void ajouter(Utilisateur u) {
        String req = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, langue) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {

            pst.setString(1, u.getNom());
            pst.setString(2, u.getPrenom());
            pst.setString(3, u.getEmail());
            pst.setString(4, u.getMdp());
            pst.setString(5, u.getRole());   // Ajouté
            pst.setString(6, u.getLangue()); // Ajouté

            pst.executeUpdate();
            System.out.println("Utilisateur " + u.getNom() + " ajouté avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    public List<Utilisateur> afficherTout() {
        List<Utilisateur> liste = new ArrayList<>();
        String req = "SELECT * FROM utilisateur";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {

            while (rs.next()) {
                Utilisateur u = new Utilisateur();
                u.setId(rs.getInt("id_user"));
                u.setNom(rs.getString("nom"));
                u.setPrenom(rs.getString("prenom"));
                u.setEmail(rs.getString("email"));
                u.setMdp(rs.getString("mot_de_passe"));
                u.setRole(rs.getString("role"));
                u.setLangue(rs.getString("langue"));
                liste.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public void modifier(Utilisateur u) {
        String req = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, mot_de_passe = ?, role = ?, langue = ? WHERE id_user = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {

            pst.setString(1, u.getNom());
            pst.setString(2, u.getPrenom());
            pst.setString(3, u.getEmail());
            pst.setString(4, u.getMdp());
            pst.setString(5, u.getRole());
            pst.setString(6, u.getLangue());
            pst.setInt(7, u.getId());

            pst.executeUpdate();
            System.out.println("Utilisateur ID " + u.getId() + " mis à jour !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimer(int id) {
        String req = "DELETE FROM utilisateur WHERE id_user = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {

            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Utilisateur ID " + id + " supprimé !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}