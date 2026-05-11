package utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class GPSClient {

    /**
     * Récupère la ville et le pays basés sur l'adresse IP publique.
     * @return String "Ville, Pays" ou "Position inconnue"
     */
    public static String getLocalisation() {
        try {
            // URL de l'API gratuite (limite de 45 requêtes/min)
            URL url = new URL("http://ip-api.com/json/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000); // Timeout court (3s) pour ne pas bloquer le login si internet est lent

            // Lecture de la réponse JSON
            BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) {
                response.append(line);
            }
            rd.close();

            // Parsing du JSON
            JSONObject obj = new JSONObject(response.toString());

            // L'API renvoie un champ "status"
            if ("success".equalsIgnoreCase(obj.getString("status"))) {
                String ville = obj.getString("city");
                String pays = obj.getString("country");
                return ville + ", " + pays;
            }

        } catch (Exception e) {
            System.err.println("Impossible de récupérer la géolocalisation : " + e.getMessage());
        }

        return "Position inconnue";
    }
}