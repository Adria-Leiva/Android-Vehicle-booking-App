package cat.copernic.backendProjecte3.service;

import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Servei per a l'enviament de correus electrònics.
 * <p>
 * Aquesta classe utilitza {@link JavaMailSender} per enviar correus bàsics i correus de recuperació de contrasenya.
 * Proporciona mètodes genèrics per a l'enviament de missatges i mètodes específics segons les necessitats de l'aplicació.
 * </p>
 * 
 * @author rbn31
 */
@Service
public class EmailService {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(EmailService.class.getName());

    /**
     * Component de Spring per enviar correus electrònics.
     * Es configura mitjançant la propietat de l'aplicació.
     */
    @Autowired
    private JavaMailSender mailSender;

    /**
     * Envia un correu electrònic simple.
     *
     * @param to      Adreça de correu del destinatari.
     * @param subject Assumpte del correu.
     * @param text    Contingut del missatge.
     */
    public void sendEmail(String to, String subject, String text) {

        logger.info("Intentant enviar email a: " + to + " amb assumpte: " + subject);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);

        logger.info("Email enviat correctament a: " + to);
    }

    /**
     * Envia un correu electrònic específic per a la recuperació de contrasenya.
     * <p>
     * El missatge conté un codi que l'usuari ha d'utilitzar per restablir la seva contrasenya.
     * </p>
     *
     * @param to   Adreça de correu del destinatari.
     * @param code Codi de recuperació generat pel sistema.
     */
    public void sendRecoveryEmail(String to, String code) {
        String subject = "Password Recovery ";
        String text = "Your recovery code is: " + code;
        sendEmail(to, subject, text);
    }
}