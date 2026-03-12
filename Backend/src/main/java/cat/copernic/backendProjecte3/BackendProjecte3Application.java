package cat.copernic.backendProjecte3;

import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.Vehicle;

import java.io.IOException;

import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/*
import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import cat.copernic.backendProjecte3.enums.TipusVehicle;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.repository.ClientRepository;
import cat.copernic.backendProjecte3.repository.ReservaRepository;
import cat.copernic.backendProjecte3.repository.VehicleRepository;
*/

@SpringBootApplication
public class BackendProjecte3Application implements CommandLineRunner {

    /**
     * INICI D'APLICACIÓ
     * En aquest punt encara SpringBoot no està "actiu"
     * 
     * @param args
     */
    public static void main(String[] args) {
        configurarLogger(); // Configurar logger abans de arrancar SpringBoot
        SpringApplication.run(BackendProjecte3Application.class, args); // Arrancar Spring
    }

    /**
     * CONFIGURACIÓ DEL LOGGER
     * Aquest mètode configura un FileHandler per al logger de Java, que escriurà
     * els logs en un fitxer "backend.log" dins d'una carpeta "logs".
     */
    private static void configurarLogger() {
        try {
            // Crear la carpeta "logs" si no existeix
            new java.io.File("Backend/logs").mkdirs();

            // Crear un FileHandler que escrigui en "logs/backend.log"
            FileHandler fh = new FileHandler("Backend/logs/backend.log", 1024 * 1024, 5, true);

            // Configurar el format del log
            fh.setFormatter(new SimpleFormatter());

            // Afegir el FileHandler al logger global
            Logger.getLogger("").addHandler(fh);
            Logger.getLogger(BackendProjecte3Application.class.getName()).info("Logger configurado correctamente");
        } 
        catch (IOException e) {
            // Si hi ha un error configurant el logger, escriure un missatge d'error a la consola
            System.err.println("No se pudo configurar el logger: " + e);
        }
    }

    

    /***
     * Inici d'aplicació SpringBoot, si implementem la interficie CommandLineRunner
     * 
     * Aquí ja està inicialitzada tota la maquinaria de SpringBoot
     */
    @Override
    public void run(String... args) throws Exception {

        //System.out.println("Inserint dades de prova...");

        try {
            Client clientVip = crearClientExemple();
            Client clientVip2 = crearClientExemple2();

            Vehicle cotxeElectring = crearVehicleExemple();

            crearReservaExemple(clientVip, cotxeElectring);
            crearReservaExemple(clientVip2, cotxeElectring);

            //System.out.println("Dades inserides correctament.");
        } catch (Exception e) {
            //System.err.println("ERROR inserint dades de prova: " + e.getMessage());
        }
    }

    private Client crearClientExemple() {
        /*Client c = new Client();
        c.setNomComplet("Maria Fernandez Gutierrez");
        c.setEmail("maria@test.com");
        c.setPassword(PasswordHasher.encode("123456"));
        c.setDni("44556677D");
        c.setRol(UserRole.CLIENT);

        c.setAdreca("C/ Exemple, 12, Barcelona");
        c.setNacionalitat("Espanyola");
        c.setTipusLlicencia("B");
        c.setDataCaducitatDocument(LocalDate.of(2030, 12, 31));
        c.setDataCaducitatLlicencia(LocalDate.of(2032, 6, 30));
        c.setNumeroTargetaCredit("1234567890123456");

        return clientRepo.save(c);*/
        return null;
    }

    private Client crearClientExemple2() {
        /*
        Client c = new Client();
        c.setNomComplet("Adria Lopez Sanchez");
        c.setEmail("adria@test.com");
        c.setPassword(PasswordHasher.encode("123456"));
        c.setDni("00000000D");
        c.setRol(UserRole.CLIENT);

        c.setAdreca("C/ Exemple, 12, Barcelona");
        c.setNacionalitat("Espanyola");
        c.setTipusLlicencia("B");
        c.setDataCaducitatDocument(LocalDate.of(2030, 12, 31));
        c.setDataCaducitatLlicencia(LocalDate.of(2032, 6, 30));
        c.setNumeroTargetaCredit("0000000000000000");

        return clientRepo.save(c);
        */
        return null;
    }

    private Vehicle crearVehicleExemple() {
        /*
        Vehicle v = new Vehicle();
        v.setMatricula("9988GTI");
        v.setTipusVehicle(TipusVehicle.COTXE);
        v.setMotor("Elèctric");
        v.setPreuHora(new BigDecimal("25.00"));
        v.setFiancaEstandard(new BigDecimal("400.00"));
        return vehicleRepo.save(v);
        */
        return null;
    }

    private void crearReservaExemple(Client c, Vehicle v) {
        /*
        Reserva r = new Reserva();
        r.setClient(c);
        r.setVehicle(v);
        r.setDataInici(LocalDate.now().plusWeeks(1));
        r.setDataFi(LocalDate.now().plusWeeks(1).plusDays(3));
        r.setImportTotal(new BigDecimal("150.00"));
        r.setFiancaPagada(new BigDecimal("300.00"));
        reservaRepo.save(r);
        */
    }
}