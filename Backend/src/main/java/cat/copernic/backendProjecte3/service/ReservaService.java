/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.Reserva;
import cat.copernic.backendProjecte3.entities.Vehicle;
import cat.copernic.backendProjecte3.enums.EstatVehicle;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.exceptions.ReservaDatesNoValidsException;
import cat.copernic.backendProjecte3.exceptions.ReservaNoTrobadaException;
import cat.copernic.backendProjecte3.exceptions.VehicleNoDisponibleException;
import cat.copernic.backendProjecte3.repository.ClientRepository;
import cat.copernic.backendProjecte3.repository.ReservaRepository;
import cat.copernic.backendProjecte3.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author manel
 */
@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepo;
@Autowired
    private EmailService emailService;

    @Autowired
    private VehicleRepository vehicleRepo;

    @Autowired
    private ClientRepository clientRepo;

    @Autowired
    private EmailService emailService;
    
    @Autowired
    private UserLogic userLogic;


    public List<Reserva> obtenirTotes() {
        return reservaRepo.findAll();
    }

    public Reserva obtenirPerId(Long id) throws ReservaNoTrobadaException {
        return reservaRepo.findById(id)
                .orElseThrow(() -> new ReservaNoTrobadaException("Reserva no trobada: " + id));
    }

    public List<Reserva> obtenirPerClient(String email) {
        return reservaRepo.findByClient_Email(email);
    }

    @Transactional
    public void eliminarReserva(Long id) {
        reservaRepo.deleteById(id);
    }
    
    //TODO: recuperar totes les reserves

    //TODO: recuperar una reserva
    
    //TODO: consultar en un rang de dates els vehicles no reservats
    
    //TODO: lliurar vehicle

    /***
     * Crea una reserva entre dies dates pel client i vehicle solicitat
     * @param emailClient
     * @param matricula
     * @param inici
     * @param fi
     * @param userName
     * @return 
     * @throws cat.copernic.backendProjecte3.exceptions.ReservaDatesNoValidsException les dates no son vàlides
     * @throws cat.copernic.backendProjecte3.exceptions.VehicleNoDisponibleException el vehicle està de baixa
     */
    @Transactional
    public Reserva crearReserva(String emailClient, String matricula, LocalDate inici, LocalDate fi, String userName) 
            throws ReservaDatesNoValidsException, VehicleNoDisponibleException, AccesDenegatException {
        
        // Control de ROL
        UserRole rol = userLogic.getRole(userName).orElseThrow();
        if (rol != UserRole.CLIENT && rol != UserRole.AGENT && rol != UserRole.ADMIN) {
            throw new AccesDenegatException("Rol no vàlid");
        }
        
        // Validacio dates
        if (inici.isAfter(fi)) {
            throw new ReservaDatesNoValidsException("La data d'inici abans que data final!!");
        }
        if (inici.isBefore(LocalDate.now())) {
            throw new ReservaDatesNoValidsException("Reserva en el passat!!");
        }

        // Validació disponibilitat
        List<Reserva> reserves = reservaRepo.findReservasSolapadas(matricula, inici, fi);
        if (!reserves.isEmpty()) {
            throw new ReservaDatesNoValidsException("Vehicle no disponible en aquestes dates");
        }

        // Client i vehicle
        Client client = clientRepo.findById(emailClient).orElseThrow(() -> new RuntimeException("Client no trobat"));
        Vehicle vehicle = vehicleRepo.findById(matricula).orElseThrow(() -> new RuntimeException("Vehicle no trobat"));
        
        if (vehicle.getEstatVehicle().equals(EstatVehicle.BAIXA))
            throw new VehicleNoDisponibleException("El vehicle està fora de servei");

        // Creem reserva
        Reserva reserva = new Reserva();
        reserva.setClient(client);
        reserva.setVehicle(vehicle);
        reserva.setDataInici(inici);
        reserva.setDataFi(fi);

        // Calculem dies entre dates
        long dies = ChronoUnit.DAYS.between(inici, fi);
        dies = (dies == 0 ? 1 : dies);
        
        // El preu hora per 24 hores i pels dies de lloguer
        BigDecimal importTotal = vehicle.getPreuHora().multiply(new BigDecimal(24)).multiply(new BigDecimal(dies));
        
        reserva.setImportTotal(importTotal);
        reserva.setFiancaPagada(vehicle.getFiancaEstandard());

        // 2. Guardamos la reserva en la base de datos
        Reserva reservaGuardada = reservaRepo.save(reserva);

        // 3. Intentamos enviar el correo electrónico
        try {
            // Enviamos el objeto guardado (que ya tiene ID y todas las relaciones)
            emailService.enviarConfirmacionReserva(reservaGuardada);
        } catch (Exception e) {
            // Importante: No lanzamos excepción aquí para que no se haga Rollback 
            // de la reserva si el servidor de correo falla.
            System.err.println("Error enviant el correu de confirmació: " + e.getMessage());
        }

        return reservaGuardada;
    }

    @Transactional
    public void anularReserva(Long idReserva, String userName) throws ReservaNoTrobadaException, AccesDenegatException {
        
        // 1. Control de ROL
        UserRole rol = userLogic.getRole(userName).orElseThrow();
        if (rol != UserRole.CLIENT && rol != UserRole.AGENT && rol != UserRole.ADMIN) {
            throw new AccesDenegatException("Rol no vàlid");
        }
        
        // 2. Obtener la reserva
        Reserva reserva = obtenirPerId(idReserva);
        LocalDate hoy = LocalDate.now();
        LocalDate fechaInicio = reserva.getDataInici();
        
        // 3. Calcular diferencia de días
        long diasDiferencia = ChronoUnit.DAYS.between(hoy, fechaInicio);
        
        BigDecimal importeADevolver = BigDecimal.ZERO;
        String mensajeEmail;

        if (diasDiferencia >= 7) {
            // Devolución total (Importe + Fianza)
            importeADevolver = reserva.getImportTotal().add(reserva.getFiancaPagada());
            mensajeEmail = "Your reservation has been successfully cancelled. " +
                           "The total amount of the reservation will be refunded: " + importeADevolver + "€.";
        } else {
            // No hay devolución
            mensajeEmail = "Your reservation has been cancelled. " +
                           "According to our policy (cancellation with less than 7 days notice), no refund will be issued.";
        }

        // 4. Eliminar la reserva de la base de datos
        reservaRepo.delete(reserva);

        // 5. Enviar el email al cliente
        try {
            emailService.sendEmail(
                reserva.getClient().getEmail(), 
                "Reservation Cancellation #" + idReserva, 
                mensajeEmail
            );
        } catch (Exception e) {
            // Opcional: Loguear error pero no detener la ejecución si falla el email
            System.err.println("Error enviant l'email: " + e.getMessage());
        }
    }
}