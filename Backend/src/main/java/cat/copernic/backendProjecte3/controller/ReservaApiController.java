package cat.copernic.backendProjecte3.controller;

import java.util.List;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cat.copernic.backendProjecte3.entities.Reserva;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.exceptions.ReservaNoTrobadaException;
import cat.copernic.backendProjecte3.entities.ReservaRequestDTO;
import cat.copernic.backendProjecte3.entities.ReservaResponseDTO;
import cat.copernic.backendProjecte3.service.ReservaService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/reserves")
public class ReservaApiController {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(ReservaApiController.class.getName());

    @Autowired
    private ReservaService reservaService;

    // MÈTODE PER OBTENIR TOTES LES RESERVES
    @GetMapping("/all")
    public ResponseEntity<List<Reserva>> findAll() {

        logger.info("Peticio rebuda per obtenir totes les reserves");

        List<Reserva> reserves = reservaService.obtenirTotes();

        logger.info("Nombre de reserves retornades: " + reserves.size());

        return ResponseEntity.ok(reserves);
    }

    // MÈTODE PER OBTENIR LES RESERVES D'UN USUARI PER EMAIL
    @GetMapping("/user/{email}")
    public ResponseEntity<List<Reserva>> getReservesByUserEmail(@PathVariable String email) {

        logger.info("Peticio per obtenir reserves del client amb email: " + email);

        List<Reserva> reserves = reservaService.obtenirPerClient(email);
        
        if (reserves.isEmpty()) {

            logger.info("No hi ha reserves per l'usuari: " + email);

            return ResponseEntity.noContent().build();
        }

        logger.info("Reserves trobades per l'usuari " + email + ": " + reserves.size());

        return ResponseEntity.ok(reserves);
    }
    
    @PostMapping("/ferReserva")
    public ResponseEntity<?> ferReserva(@RequestBody ReservaRequestDTO request) {
        try {
            // Llamamos a tu método de Service con los datos del DTO
            Reserva reservaCreada = reservaService.crearReserva(
                    request.getEmailClient(),
                    request.getMatricula(),
                    request.getInici(),
                    request.getFi(),
                    request.getUserName()
            );

            // Devolvemos el ID en el DTO de respuesta
            return ResponseEntity.ok(new ReservaResponseDTO(reservaCreada.getIdReserva()));

        } catch (Exception e) {
            // Capturamos tus excepciones (ReservaDatesNoValidsException, etc.) 
            // y devolvemos el mensaje de error para que Android lo muestre si quiere
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // MÈTODE PER ELIMINAR UNA RESERVA
    // MODIFICAR EL MÉTODO DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarReserva(@PathVariable Long id, @RequestParam String userName) {

        logger.info("Peticio per anul·lar reserva amb id: " + id + " per usuari: " + userName);

        try {
            reservaService.anularReserva(id, userName);
            logger.info("Reserva anul·lada correctament amb id: " + id);
            return ResponseEntity.ok("Reserva anul·lada amb èxit");

        } 
        catch (ReservaNoTrobadaException e) {
            logger.warning("Intent d'anul·lar reserva inexistent amb id: " + id);
            return ResponseEntity.status(404).body("Reserva no trobada");
        } 
        catch (AccesDenegatException e) {
            logger.warning("Acces denegat per anul·lar reserva amb id: " + id + " usuari: " + userName);
            return ResponseEntity.status(403).body("No tens permís");

        } 
        catch (Exception e) {
            logger.severe("Error inesperat anul·lant reserva amb id " + id + ": " + e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}