package services;

import entities.Utilisateur;
import tools.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import utils.PasswordUtils;
import java.time.LocalDate;

public class ServiceUtilisateur implements IService<Utilisateur> {


    public void updateDernierePosition(String email, String position) {
        String req = "UPDATE utilisateur SET derniere_localisation = ? WHERE email = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, position);
            pst.setString(2, email);
            pst.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur updateDernierePosition : " + e.getMessage());
        }
    }

    public boolean emailExiste(String email) {
        String req = "SELECT count(*) FROM utilisateur WHERE email = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, email);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur emailExiste : " + e.getMessage());
        }
        return false;
    }

    public void changerStatut(int id, String nouveauStatut) {
        String req = "UPDATE utilisateur SET statut = ? WHERE id_user = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, nouveauStatut);
            pst.setInt(2, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Utilisateur chercherParEmail(String email) {
        String req = "SELECT * FROM utilisateur WHERE email = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, email);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapResultSetToUtilisateur(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void ajouter(Utilisateur u) {
        String req = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, langue, statut, photo_url, derniere_localisation, telephone) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, u.getNom());
            pst.setString(2, u.getPrenom());
            pst.setString(3, u.getEmail());
            pst.setString(4, u.getMdp());
            pst.setString(5, u.getRole());
            pst.setString(6, u.getLangue());
            pst.setString(7, u.getStatut());
            pst.setString(8, u.getPhotoUrl());
            pst.setString(9, u.getDerniere_localisation());
            pst.setString(10, u.getTelephone());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void modifier(Utilisateur u) {
        // Suppression du hachage automatique ici
        String req = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, mot_de_passe = ?, role = ?, langue = ?, statut = ?, photo_url = ?, derniere_localisation = ?, telephone = ?, code_reset = NULL WHERE id_user = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, u.getNom());
            pst.setString(2, u.getPrenom());
            pst.setString(3, u.getEmail());

            pst.setString(4, u.getMdp());

            pst.setString(5, u.getRole());
            pst.setString(6, u.getLangue());
            pst.setString(7, u.getStatut());
            pst.setString(8, u.getPhotoUrl());
            pst.setString(9, u.getDerniere_localisation());
            pst.setString(10, u.getTelephone());
            pst.setInt(11, u.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void supprimer(int id) {
        String req = "DELETE FROM utilisateur WHERE id_user = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Utilisateur> afficherTout() {
        List<Utilisateur> liste = new ArrayList<>();
        String req = "SELECT * FROM utilisateur";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                liste.add(mapResultSetToUtilisateur(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    private Utilisateur mapResultSetToUtilisateur(ResultSet rs) throws SQLException {
        // Vérifie que ton constructeur Utilisateur accepte bien le téléphone à la fin
        Utilisateur u = new Utilisateur(
                rs.getInt("id_user"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getString("mot_de_passe"),
                rs.getString("role"),
                rs.getString("langue"),
                rs.getString("statut"),
                rs.getString("photo_url"),
                rs.getString("derniere_localisation")
        );
        u.setTelephone(rs.getString("telephone")); // On l'ajoute via le setter
        return u;
    }


    public String genererEtEnregistrerCode(String email) {
        String code = String.valueOf((int) ((Math.random() * (999999 - 100000)) + 100000));
        String req = "UPDATE utilisateur SET code_reset = ? WHERE email = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, code);
            pst.setString(2, email);
            pst.executeUpdate();
            return code;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean verifierCode(String email, String codeSaisi) {
        String req = "SELECT count(*) FROM utilisateur WHERE email = ? AND code_reset = ?";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setString(1, email);
            pst.setString(2, codeSaisi);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public int getCount(String condition) {
        int count = 0;
        String req = "SELECT COUNT(*) FROM utilisateur " + (condition == null || condition.isEmpty() ? "" : " " + condition);
        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            if (rs.next()) count = rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getCount MySQL : " + e.getMessage());
        }
        return count;
    }

    public Map<String, Integer> getInscriptionsParMois() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String req = "SELECT DATE_FORMAT(date_creation, '%b') as mois, COUNT(*) as nb " +
                "FROM utilisateur " +
                "GROUP BY mois, MONTH(date_creation) " +
                "ORDER BY MONTH(date_creation)";

        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                stats.put(rs.getString("mois"), rs.getInt("nb"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getInscriptionsParMois : " + e.getMessage());
        }
        return stats;
    }

    public Map<String, Integer> getInscriptionsParJour() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String req = "SELECT DATE_FORMAT(date_creation, '%d/%m') as jour, COUNT(*) as nb " +
                "FROM utilisateur " +
                "WHERE date_creation >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                "GROUP BY jour, DATE(date_creation) " +
                "ORDER BY DATE(date_creation)";

        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                stats.put(rs.getString("jour"), rs.getInt("nb"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getInscriptionsParJour : " + e.getMessage());
        }
        return stats;
    }

    public Map<String, Integer> getInscriptionsParJourFiltre(LocalDate date) {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String req = "SELECT COUNT(*) as nb FROM utilisateur WHERE DATE(date_creation) = ?";

        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {
            pst.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    stats.put(date.toString(), rs.getInt("nb"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur getInscriptionsParJourFiltre : " + e.getMessage());
        }
        return stats;
    }

    public int getNewEventCount() {
        int count = 0;
        String req = "SELECT COUNT(*) FROM utilisateur WHERE DATE(date_creation) = CURDATE()";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getNewEventCount : " + e.getMessage());
        }
        return count;
    }

    public List<String> getDernieresActivites() {
        List<String> activites = new ArrayList<>();
        String req = "SELECT nom, prenom, role FROM utilisateur ORDER BY id_user DESC LIMIT 5";
        try (Connection c = ConnexionBD.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                activites.add("🆕 " + rs.getString("prenom") + " " + rs.getString("nom") + " (" + rs.getString("role") + ")");
            }
        } catch (SQLException e) {
            System.err.println("Erreur getDernieresActivites : " + e.getMessage());
        }
        return activites;
    }
    public boolean telephoneExiste(String telephone) {
        String req = "SELECT count(*) FROM utilisateur WHERE telephone = ?";
        // On utilise la même logique que tes autres méthodes avec ConnexionBD
        try (Connection c = ConnexionBD.getInstance().getConnection();
             PreparedStatement pst = c.prepareStatement(req)) {

            pst.setString(1, telephone);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur vérification téléphone : " + e.getMessage());
        }
        return false;
    }
}