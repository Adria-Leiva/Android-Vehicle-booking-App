/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import cat.copernic.backendProjecte3.entities.Reserva;

/**
 *
 * @author rbn31
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
 // Método específico para recuperación de contraseña
    public void sendRecoveryEmail(String to, String code) {
        String subject = "Recuperación de contraseña";
        String text = "Tu código de recuperación es: " + code;
        sendEmail(to, subject, text);
    }


    public void enviarConfirmacionReserva(Reserva reserva) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@tudominio.com");
        message.setTo(reserva.getClient().getEmail()); // El email del cliente
        message.setSubject("Confirmació de la teva reserva #" + reserva.getIdReserva());
        
        String cuerpo = "Hola " + reserva.getClient().getNomComplet() + ",\n\n" +
                "La teva reserva s'ha realitzat correctament.\n" +
                "Vehicle: " + reserva.getVehicle().getNom() +  "\n" +
                "Matrícula: " + reserva.getVehicle().getMatricula() + "\n" +
                "Dates: del " + reserva.getDataInici() + " al " + reserva.getDataFi() + "\n" +
                "Import Total: " + reserva.getImportTotal() + "€\n\n" +
                "Gràcies per confiar en nosaltres!";
        
        message.setText(cuerpo);
        mailSender.send(message);
    }
}