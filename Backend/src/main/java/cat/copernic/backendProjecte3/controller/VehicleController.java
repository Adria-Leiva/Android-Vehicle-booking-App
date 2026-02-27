package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.entities.Vehicle;
import cat.copernic.backendProjecte3.service.VehicleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLADOR REST PER A VEHICLES.
 * Gestiona les peticions HTTP relacionades amb els vehicles.
 */
@RestController
@RequestMapping("/vehicles")    
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    /**
     * OBTÉ TOTS ELS VEHICLES ACTIUS.
     * Només retorna vehicles amb estat = ALTA.
     * 
     * @return Llista de vehicles actius
     */
    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.obtenirTotsActius();
    }

    /**
     * OBTÉ ELS VEHICLES DISPONIBLES PER UN RANG DE DATES.
     * Retorna vehicles en estat ALTA que NO tenen reserves que es solapin amb el període.
     * 
     * @param startDate Data d'inici del període (format: YYYY-MM-DD)
     * @param endDate Data de fi del període (format: YYYY-MM-DD)
     * @return Llista de vehicles disponibles per les dates especificades
     */
    @GetMapping("/available")
    public List<Vehicle> retrieveAvailableVehicles(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        return vehicleService.obtenirDisponiblesPerDates(startDate, endDate);
    }

    /**
     * OBTÉ UN VEHICLE PER LA SEVA MATRÍCULA.
     * 
     * @param matricula Matrícula del vehicle
     * @return Vehicle trobat
     */
    @GetMapping("/{matricula}")
    public Vehicle getVehicleById(@PathVariable String matricula) {
        return vehicleService.obtenirPerId(matricula);
    }

    /**
     * CREA UN NOU VEHICLE.
     * 
     * @param vehicle Dades del vehicle a crear
     * @return Vehicle creat
     */
    @PostMapping
    public Vehicle createVehicle(@RequestBody Vehicle vehicle) {
        return vehicleService.guardarVehicle(vehicle);
    }

    /**
     * ELIMINA UN VEHICLE PER LA SEVA MATRÍCULA.
     * 
     * @param matricula Matrícula del vehicle a eliminar
     */
    @DeleteMapping("/{matricula}")
    public void deleteVehicle(@PathVariable String matricula) {
        vehicleService.eliminarVehicle(matricula);
    }
}