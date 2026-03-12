package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.exceptions.ErrorAltaException;
import cat.copernic.backendProjecte3.exceptions.ErrorDeleteException;
import cat.copernic.backendProjecte3.repository.ClientRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClientService {
    
    // Creació del logger que farà servir la classe
    private static final Logger logger = Logger.getLogger(ClientService.class.getName());

    @Autowired
    private ClientRepository clientRepo;

    /***
     * 
     * @return 
     */
    public List<Client> obtenirTots() {
        logger.info("Recuperant tots els clients");
        return clientRepo.findAll();
    }

    /***
     * 
     * @param email
     * @return 
     */
    public Client obtenirPerId(String email) {
        logger.info("Buscant client amb email: " + email);

        return clientRepo.findById(email)
                .orElseThrow(() -> {
                    logger.warning("Client no trobat amb email: " + email);
                    return new RuntimeException("Client no trobat amb email: " + email);
                });
    }

    /***
     * 
     * @param email
     * @throws ErrorDeleteException 
     */
    @Transactional
    public void eliminarClient(String email) throws ErrorDeleteException {

        logger.info("Intentant eliminar client amb email: " + email);

        if (!clientRepo.existsById(email)) {
            logger.warning("No es pot eliminar el client perquè no existeix: " + email);
            throw new ErrorDeleteException("No es pot eliminar: Client no existeix");
        }

        clientRepo.deleteById(email);
        logger.info("Client eliminat correctament amb email: " + email);
    }

    /***
     * 
     * @param client
     * @return 
     */
    @Transactional
    public Client guardarClient(Client client) {

        logger.info("Guardant client amb email: " + client.getEmail());

        Client saved = clientRepo.save(client);

        logger.info("Client guardat correctament amb email: " + saved.getEmail());
        return saved;
    }

    /***
     * 
     * @param dadesClient
     * @param passwordEnClar
     * @return
     * @throws ErrorAltaException 
     */
    @Transactional
    public Client registrarNouClient(Client dadesClient, String passwordEnClar) throws ErrorAltaException {

        logger.info("Intentant registrar nou client amb email: " + dadesClient.getEmail());

        // Validar email
        if (dadesClient.getEmail() == null || dadesClient.getEmail().isBlank()) {
            logger.warning("Intent de registre sense email");
            throw new ErrorAltaException("Email obligatori");
        }
        // Validar nom complet
        if (dadesClient.getNomComplet() == null || dadesClient.getNomComplet().isBlank()) {
            logger.warning("Intent de registre sense nom complet per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Nom complet obligatori");
        }
        // Validar DNI (8 números + 1 letra)
        if (dadesClient.getDni() == null || !dadesClient.getDni().matches("\\d{8}[A-Za-z]")) {
            logger.warning("DNI invàlid durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("DNI invàlid. Format correcte: 8 números + 1 lletra");
        }
        // Validar tipus de document
        if (dadesClient.getTipusLlicencia() == null || dadesClient.getTipusLlicencia().isBlank()) {
            logger.warning("Tipus de llicència absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Tipus de llicència obligatori");
        }
        // Validar data de caducitat del document
        if (dadesClient.getDataCaducitatDocument() == null) {
            logger.warning("Data caducitat document absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Data de caducitat del document obligatoria");
        }
        // Validar data de caducitat de la llicència
        if (dadesClient.getDataCaducitatLlicencia() == null) {
            logger.warning("Data caducitat llicència absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Data de caducitat de la llicència obligatoria");
        }
        // Validar número de targeta de crèdit
        if (dadesClient.getNumeroTargetaCredit() == null || dadesClient.getNumeroTargetaCredit().isBlank()) {
            logger.warning("Número de targeta absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Número de targeta de crèdit obligatori");
        }
        // Validar adreça
        if (dadesClient.getAdreca() == null || dadesClient.getAdreca().isBlank()) {
            logger.warning("Adreça absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Adreça obligatoria");
        }
        // Validar nacionalitat
        if (dadesClient.getNacionalitat() == null || dadesClient.getNacionalitat().isBlank()) {
            logger.warning("Nacionalitat absent durant registre per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Nacionalitat obligatoria");
        } 
        // Validar password
        if (passwordEnClar == null || passwordEnClar.isBlank()) {
            logger.warning("Intent de registre sense password per email: " + dadesClient.getEmail());
            throw new ErrorAltaException("Password obligatori");
        }

        // Verificar que no existeix un client amb el mateix email
        if (clientRepo.existsById(dadesClient.getEmail())) {
            logger.warning("Intent de registre amb email ja existent: " + dadesClient.getEmail());
            throw new ErrorAltaException("Ja existeix un usuari amb aquest email");
        }

        // Encriptar password
        dadesClient.setPassword(PasswordHasher.encode(passwordEnClar));

        // Guardar cliente
        Client saved = clientRepo.save(dadesClient);

        logger.info("Client registrat correctament amb email: " + saved.getEmail());

        return saved;
    }
}