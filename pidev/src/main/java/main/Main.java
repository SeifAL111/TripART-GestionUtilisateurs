package main;

import entities.Utilisateur;
import services.ServiceUtilisateur;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ServiceUtilisateur su = new ServiceUtilisateur();

        // 1. TEST AJOUT
        // Ajout du 9ème paramètre : le téléphone (ex: "+21622111333")
        System.out.println("--- Test Ajout ---");
        Utilisateur nouveau = new Utilisateur(
                "Bourguiba",
                "Ali",
                "alibourguiba@gmail.com",
                "password123",
                "User",
                "Français",
                "Actif",
                "avatar_par_defaut.png",
                "+21622111333" // <-- NOUVEAU : Téléphone ajouté
        );
        su.ajouter(nouveau);

        // 2. AFFICHAGE INITIAL
        System.out.println("\n--- Liste des utilisateurs en base ---");
        afficherLaListe(su.afficherTout());

        // 3. TEST MODIFICATION
        // Ajout du 10ème paramètre pour la modification (ID + 9 champs)
        System.out.println("\n--- Test Modification de l'ID 1 ---");
        Utilisateur modif = new Utilisateur(
                1, // ID
                "Ben Salah",
                "Mohamed",
                "mohamed.new@mail.com",
                "987654",
                "Admin",
                "Anglais",
                "Actif",
                "nouveau_profil.jpg",
                "+21655888999" // <-- NOUVEAU : Téléphone ajouté
        );
        su.modifier(modif);

        // 4. TEST CHANGEMENT DE STATUT
        System.out.println("\n--- Test Désactivation de l'ID 1 ---");
        su.changerStatut(1, "Inactif");

        // 5. AFFICHAGE FINAL
        System.out.println("\n--- Liste finale après opérations ---");
        afficherLaListe(su.afficherTout());
    }

    public static void afficherLaListe(List<Utilisateur> utilisateurs) {
        if (utilisateurs == null || utilisateurs.isEmpty()) {
            System.out.println("La base est vide.");
        } else {
            for (Utilisateur u : utilisateurs) {
                System.out.println(u);
            }
        }
    }
}