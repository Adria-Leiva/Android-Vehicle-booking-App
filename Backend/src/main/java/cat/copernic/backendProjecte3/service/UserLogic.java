package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.Usuari;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.repository.UsuariRepository;
import java.util.Optional;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author manel
 */
@Service
public class UserLogic {

    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(UserLogic.class.getName());
    
    @Autowired
    UsuariRepository usuariRepository;

  
    public Optional<Usuari> buscarUsuarioPorEmail(String email) {

        logger.info("Buscant usuari per email: " + email);

        return usuariRepository.findByEmail(email);
    }

    public Optional<UserRole> login(String email, String rawPassword) throws AccesDenegatException {

        logger.info("Intent de login per usuari: " + email);

        Usuari user = usuariRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warning("Intent de login amb email inexistent: " + email);
                    System.out.println("ERROR: El email no existe en la BD");
                    return new AccesDenegatException("Usuari no existeix");
                });

        if (PasswordHasher.check(rawPassword, user.getPassword())) {

            logger.info("Login correcte per usuari: " + email);

            System.out.println("LOGIN OK");
            return Optional.of(user.getRol());

        } else {

            logger.warning("Login fallit per password incorrecta per usuari: " + email);

            System.out.println("ERROR: La contraseña no coincide");
            throw new AccesDenegatException("Bad Password");
        }
    }

    public void saveClient(Client client) {

        logger.info("Guardant client amb email: " + client.getEmail());

        // Obtenemos el usuario actual de la BD para comparar contraseñas
        Optional<Usuari> existingUser = usuariRepository.findByEmail(client.getEmail());

        if (existingUser.isPresent()) {

            logger.info("Actualitzant client existent: " + client.getEmail());

            // LÓGICA DE ACTUALIZACIÓN
            String currentPasswordHash = existingUser.get().getPassword();
            
            if (!client.getPassword().equals(currentPasswordHash)) {

                logger.info("Actualitzant password del client: " + client.getEmail());

                client.setPassword(PasswordHasher.encode(client.getPassword()));
            }

        } else {

            logger.info("Registrant nou client: " + client.getEmail());

            // LÓGICA DE REGISTRO NUEVO
            client.setPassword(PasswordHasher.encode(client.getPassword()));
        }

        client.setRol(UserRole.CLIENT);
        usuariRepository.save(client);

        logger.info("Client guardat correctament: " + client.getEmail());
    }
    
    public Optional<UserRole> getRole(String email) throws AccesDenegatException {

        logger.info("Consultant rol per usuari: " + email);

        Usuari user = usuariRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warning("Intent de consultar rol d'un usuari inexistent: " + email);
                    return new AccesDenegatException("Usuari no existeix");
                });

        return Optional.of(user.getRol());
    }
}