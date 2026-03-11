package cat.copernic.backendProjecte3.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cat.copernic.backendProjecte3.entities.Reserva;
import cat.copernic.backendProjecte3.service.ReservaService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/reserves")
public class ReservaApiController {

    @Autowired
    private ReservaService reservaService;

    // MÈTODE PER OBTENIR TOTES LES RESERVES
    @GetMapping("/all")
    public ResponseEntity<List<Reserva>> findAll() {
        List<Reserva> reserves = reservaService.obtenirTotes();
        return ResponseEntity.ok(reserves);
    }

    // MÈTODE PER OBTENIR LES RESERVES D'UN USUARI PER EMAIL
    @GetMapping("/user/{email}")
    public ResponseEntity<List<Reserva>> getReservesByUserEmail(@PathVariable String email) {
        List<Reserva> reserves = reservaService.obtenirPerClient(email);
        
        if (reserves.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(reserves);
    }
    
    // MÈTODE PER ELIMINAR UNA RESERVA
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarReserva(@PathVariable Long id) {
        try {
            reservaService.eliminarReserva(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
