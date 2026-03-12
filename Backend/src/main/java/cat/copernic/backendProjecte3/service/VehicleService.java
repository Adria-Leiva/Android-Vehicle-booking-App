package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.entities.Vehicle;
import cat.copernic.backendProjecte3.enums.EstatVehicle;
import cat.copernic.backendProjecte3.enums.TipusVehicle;
import cat.copernic.backendProjecte3.repository.ReservaRepository;
import cat.copernic.backendProjecte3.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author manel
 */
@Service
public class VehicleService {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(VehicleService.class.getName());

    @Autowired
    private VehicleRepository vehicleRepo;

    @Autowired
    private ReservaRepository reservaRepo;

    public List<Vehicle> obtenirTots() {
        logger.info("Recuperant tots els vehicles");
        return vehicleRepo.findAll();
    }

    /**
     * OBTÉ TOTS ELS VEHICLES ACTIUS.
     * Només retorna vehicles amb estat = ALTA.
     * 
     * @return Llista de vehicles actius
     */
    public List<Vehicle> obtenirTotsActius() {
        logger.info("Recuperant tots els vehicles actius");
        return vehicleRepo.findAllActive();
    }

    /**
     * OBTÉ UN VEHICLE PER MATRÍCULA.
     * 
     * @param matricula Matrícula del vehicle
     * @return Vehicle trobat
     */
    public Vehicle obtenirPerId(String matricula) {
        logger.info("Buscant vehicle amb matrícula: " + matricula);

        return vehicleRepo.findById(matricula)
                .orElseThrow(() -> {
                    logger.warning("Vehicle no trobat amb matrícula: " + matricula);
                    return new RuntimeException("Vehicle no trobat: " + matricula);
                });
    }

    @Transactional
    public Vehicle guardarVehicle(Vehicle vehicle) {
        logger.info("Guardant vehicle amb matrícula: " + vehicle.getMatricula());

        Vehicle saved = vehicleRepo.save(vehicle);

        logger.info("Vehicle guardat correctament amb matrícula: " + saved.getMatricula());
        return saved;
    }

    @Transactional
    public void eliminarVehicle(String matricula) {
        logger.info("Eliminant vehicle amb matrícula: " + matricula);

        vehicleRepo.deleteById(matricula);

        logger.info("Vehicle eliminat correctament amb matrícula: " + matricula);
    }
    
    public List<Vehicle> cercarVehiclesDisponibles(LocalDate inici, LocalDate fi, TipusVehicle tipus, String codiPostal) {
        logger.info("Cercant vehicles disponibles entre " + inici + " i " + fi + ", tipus: " + tipus + ", codi postal: " + codiPostal);

        // Assumeix una @Query al repositori que filtra per dates i lloc
        return vehicleRepo.findDisponibles(inici, fi, tipus, codiPostal);
    }

    /**
     * CERCA VEHICLES DISPONIBLES EN UN RANG DE DATES.
     * Retorna vehicles en estat ALTA que no tenen reserves que es solapin amb el període.
     * 
     * @param inici Data d'inici del període
     * @param fi Data de fi del període
     * @return Llista de vehicles disponibles
     */
    public List<Vehicle> obtenirDisponiblesPerDates(LocalDate inici, LocalDate fi) {
        logger.info("Consultant vehicles disponibles entre " + inici + " i " + fi);
        return vehicleRepo.findAvailableVehicles(inici, fi);
    }

    @Transactional
    public void donarDeBaixaVehicle(String matricula) {
        logger.info("Intentant donar de baixa el vehicle amb matrícula: " + matricula);

        Vehicle v = obtenirPerId(matricula);

        // Validació de negoci: No es pot donar de baixa si té reserves futures
        boolean teReservesFutures = reservaRepo.existsByVehicleAndDataFiAfter(v, LocalDate.now());
        if (teReservesFutures) {
            logger.warning("No es pot donar de baixa el vehicle perquè té reserves futures: " + matricula);
            throw new IllegalStateException("El vehicle té reserves compromeses i no es pot desactivar.");
        }

        v.setEstatVehicle(EstatVehicle.BAIXA);
        vehicleRepo.save(v);

        logger.info("Vehicle donat de baixa correctament amb matrícula: " + matricula);
    }

    @Transactional
    public void donarDeAltaVehicle(String matricula, String motiuManteniment) {
        logger.info("Intentant donar d'alta el vehicle amb matrícula: " + matricula);

        Vehicle v = obtenirPerId(matricula);
        
        v.setEstatVehicle(EstatVehicle.ALTA);
        vehicleRepo.save(v);

        logger.info("Vehicle donat d'alta correctament amb matrícula: " + matricula);
    }
}