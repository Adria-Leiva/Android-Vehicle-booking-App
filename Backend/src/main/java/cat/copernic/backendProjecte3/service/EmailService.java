package cat.copernic.backendProjecte3.service;

import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 *
 * @author rbn31
 */
@Service
public class EmailService {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(EmailService.class.getName());

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String text) {

        logger.info("Intentant enviar email a: " + to + " amb assumpte: " + subject);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);

        logger.info("Email enviat correctament a: " + to);
    }

    // Método específico para recuperación de contraseña
    public void sendRecoveryEmail(String to, String code) {

        logger.info("Enviant email de recuperació de contrasenya a: " + to);

        String subject = "Recuperación de contraseña";
        String text = "Tu código de recuperación es: " + code;

        sendEmail(to, subject, text);
    }
}