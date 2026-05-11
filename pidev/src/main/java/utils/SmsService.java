package utils;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class SmsService {

    public static final String ACCOUNT_SID = "AC679a87aefcdcb9776dfb814f7bf97c25";
    public static final String AUTH_TOKEN = "0aace32ef27d6814ea99b505815f0399";
    public static final String TWILIO_NUMBER = "+17543100227";

    public static void envoyerSMS(String destination, String contenu) {
        if (destination == null || destination.isBlank()) {
            System.err.println("❌ SMS annulé : numéro vide");
            return;
        }

        try {
            // 1. Initialisation de Twilio
            Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

            // 2. Nettoyage et formatage du numéro (ex: 22333444 -> +21622333444)
            String to = destination.trim().replaceAll("[\\s-]", "");
            if (!to.startsWith("+")) {
                if (to.length() == 8) to = "+216" + to;
                else to = "+" + to;
            }

            // 3. Envoi du message
            Message message = Message.creator(
                    new PhoneNumber(to),             // Vers qui
                    new PhoneNumber(TWILIO_NUMBER),  // Depuis quel numéro
                    contenu                          // Le texte
            ).create();

            System.out.println("✅ SMS Twilio envoyé ! SID : " + message.getSid());

        } catch (Exception e) {
            System.err.println("❌ Erreur Twilio : " + e.getMessage());
        }
    }
}