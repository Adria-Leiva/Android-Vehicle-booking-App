/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.exceptions.ErrorAltaException;
import cat.copernic.backendProjecte3.exceptions.ErrorDeleteException;
import cat.copernic.backendProjecte3.repository.ClientRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author manel
 */
@Service
public class ClientService {
    
    @Autowired
    private ClientRepository clientRepo;

    /***
     * 
     * @return 
     */
    public List<Client> obtenirTots() {
        return clientRepo.findAll();
    }

    /***
     * 
     * @param email
     * @return 
     */
    public Client obtenirPerId(String email) {
        return clientRepo.findById(email)
                .orElseThrow(() -> new RuntimeException("Client no trobat amb email: " + email));
    }

    /***
     * 
     * @param email
     * @throws ErrorDeleteException 
     */
    @Transactional
    public void eliminarClient(String email) throws ErrorDeleteException {
        if (!clientRepo.existsById(email)) {
            throw new ErrorDeleteException("No es pot eliminar: Client no existeix");
        }
        clientRepo.deleteById(email);
    }

    /***
     * 
     * @param client
     * @return 
     */
    @Transactional
    public Client guardarClient(Client client) {
        
        return clientRepo.save(client);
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

    // Validaciones obligatorias
    if (dadesClient.getEmail() == null || dadesClient.getEmail().isBlank()) {
        throw new ErrorAltaException("Email obligatori");
    }
    if (dadesClient.getNomComplet() == null || dadesClient.getNomComplet().isBlank()) {
        throw new ErrorAltaException("Nom complet obligatori");
    }
    if (dadesClient.getDni() == null || !dadesClient.getDni().matches("\\d{8}[A-Za-z]")) {
        throw new ErrorAltaException("DNI invàlid. Format correcte: 8 números + 1 lletra");
    }
    if (dadesClient.getTipusLlicencia() == null || dadesClient.getTipusLlicencia().isBlank()) {
        throw new ErrorAltaException("Tipus de llicència obligatori");
    }
    if (dadesClient.getDataCaducitatDocument() == null) {
        throw new ErrorAltaException("Data de caducitat del document obligatoria");
    }
    if (dadesClient.getDataCaducitatLlicencia() == null) {
        throw new ErrorAltaException("Data de caducitat de la llicència obligatoria");
    }
    if (dadesClient.getNumeroTargetaCredit() == null || dadesClient.getNumeroTargetaCredit().isBlank()) {
        throw new ErrorAltaException("Número de targeta de crèdit obligatori");
    }
    if (dadesClient.getAdreca() == null || dadesClient.getAdreca().isBlank()) {
        throw new ErrorAltaException("Adreça obligatoria");
    }
    if (dadesClient.getNacionalitat() == null || dadesClient.getNacionalitat().isBlank()) {
        throw new ErrorAltaException("Nacionalitat obligatoria");
    }
    if (passwordEnClar == null || passwordEnClar.isBlank()) {
        throw new ErrorAltaException("Password obligatori");
    }

    // Evitar duplicados
    if (clientRepo.existsById(dadesClient.getEmail())) {
        throw new ErrorAltaException("Ja existeix un usuari amb aquest email");
    }

    // Encriptar password
    dadesClient.setPassword(PasswordHasher.encode(passwordEnClar));

    // Guardar cliente
    return clientRepo.save(dadesClient);
}
}
