package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.entities.Vehicle;
import cat.copernic.backendProjecte3.service.VehicleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/**
 * CONTROLADOR REST PER A VEHICLES.
 * Gestiona les peticions HTTP relacionades amb els vehicles.
 */
@RestController
@RequestMapping("/vehicles")    
public class VehicleController {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(VehicleController.class.getName());

    @Autowired
    private VehicleService vehicleService;

    /**
     * OBTÉ TOTS ELS VEHICLES ACTIUS.
     * Només retorna vehicles amb estat = ALTA.
     */
    @GetMapping
    public List<Vehicle> getAllVehicles() {
        logger.info("Peticio rebuda per obtenir tots els vehicles actius");
        List<Vehicle> vehicles = vehicleService.obtenirTotsActius();
        logger.info("Vehicles actius retornats: " + vehicles.size());
        return vehicles;
    }

    /**
     * OBTÉ ELS VEHICLES DISPONIBLES PER UN RANG DE DATES.
     */
    @GetMapping("/available")
    public List<Vehicle> retrieveAvailableVehicles(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        logger.info("Consulta de vehicles disponibles entre " + startDate + " i " + endDate);
        List<Vehicle> vehicles = vehicleService.obtenirDisponiblesPerDates(startDate, endDate);
        logger.info("Vehicles disponibles trobats: " + vehicles.size());
        return vehicles;
    }

    /**
     * OBTÉ UN VEHICLE PER LA SEVA MATRÍCULA.
     */
    @GetMapping("/{matricula}")
    public Vehicle getVehicleById(@PathVariable String matricula) {
        logger.info("Peticio per obtenir vehicle amb matrícula: " + matricula);
        Vehicle vehicle = vehicleService.obtenirPerId(matricula);
        logger.info("Vehicle recuperat correctament amb matrícula: " + matricula);
        return vehicle;
    }

    /**
     * CREA UN NOU VEHICLE.
     */
    @PostMapping
    public Vehicle createVehicle(@RequestBody Vehicle vehicle) {
        logger.info("Peticio per crear vehicle amb matrícula: " + vehicle.getMatricula());
        Vehicle saved = vehicleService.guardarVehicle(vehicle);
        logger.info("Vehicle creat correctament amb matrícula: " + saved.getMatricula());
        return saved;
    }

    /**
     * ELIMINA UN VEHICLE PER LA SEVA MATRÍCULA.
     */
    @DeleteMapping("/{matricula}")
    public void deleteVehicle(@PathVariable String matricula) {
        logger.info("Peticio per eliminar vehicle amb matrícula: " + matricula);
        vehicleService.eliminarVehicle(matricula);
        logger.info("Vehicle eliminat correctament amb matrícula: " + matricula);
    }
}