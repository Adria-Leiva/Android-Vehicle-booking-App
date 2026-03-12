package cat.copernic.backendProjecte3.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cat.copernic.backendProjecte3.entities.Reserva;
import cat.copernic.backendProjecte3.entities.ReservaRequestDTO;
import cat.copernic.backendProjecte3.entities.ReservaResponseDTO;
import cat.copernic.backendProjecte3.service.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/reserves")
public class ReservaApiController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping("/all")
    public ResponseEntity<List<Reserva>> findAll() {
        List<Reserva> reserves = reservaService.obtenirTotes();
        return ResponseEntity.ok(reserves);
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<Reserva>> getReservesByUserEmail(@PathVariable String email) {
        List<Reserva> reserves = reservaService.obtenirPerClient(email);
        
        if (reserves.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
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

    
}
