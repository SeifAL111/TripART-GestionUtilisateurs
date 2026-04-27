package main;

import entites.Hebergement;
import entites.ReservationHebergement;
import services.ServiceHebergement;
import services.ServiceReservationHebergement;

import java.sql.Date;

public class MainTestCrud {
    public static void main(String[] args) {
        try {
            ServiceHebergement sh = new ServiceHebergement();
            ServiceReservationHebergement srh = new ServiceReservationHebergement();

            Hebergement h1 = new Hebergement(
                    "Hotel Paradise",
                    "Hotel",
                    "Centre ville Tunis",
                    180.0,
                    2,
                    true,
                    "Chambre confortable avec vue",
                    "Wifi, Climatisation, Piscine"
            );

            sh.ajouter(h1);

            for (Hebergement h : sh.recuperer()) {
                System.out.println(h);
            }

            ReservationHebergement r1 = new ReservationHebergement(
                    Date.valueOf("2026-05-01"),
                    Date.valueOf("2026-05-05"),
                    2,
                    720.0,
                    "Confirmée",
                    1,
                    1
            );

            srh.ajouter(r1);

            for (ReservationHebergement r : srh.recuperer()) {
                System.out.println(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}