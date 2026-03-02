package cat.copernic.backendProjecte3.service;

import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.Usuari;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.repository.UsuariRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author manel
 */
@Service
public class UserLogic {
    
    @Autowired
    UsuariRepository usuariRepository;

    /***
     * 
     * @param email
     * @param rawPassword
     * @return
     * @throws AccesDenegatException 
     */
    public Optional<UserRole> login(String email, String rawPassword) throws AccesDenegatException{
        
        UserRole ret = UserRole.NONE;
        
        Usuari user = usuariRepository.findByEmail(email).orElseThrow(()-> new AccesDenegatException("Usuari no existeix"));
        
        if (PasswordHasher.check(rawPassword, user.getPassword())) {
           ret = user.getRol();
        }
        else throw new AccesDenegatException("Bad Password");
        
        return Optional.of(ret);
    }
    
    public Optional<UserRole> getRole(String email) throws AccesDenegatException{
        
        Usuari user = usuariRepository.findByEmail(email).orElseThrow(()-> new AccesDenegatException("Usuari no existeix"));
        
        return Optional.of(user.getRol());
    }
    
    public void saveClient(Client client) {
        // Hacer hash de la contraseña antes de guardar
        client.setPassword(PasswordHasher.encode(client.getPassword()));
        client.setRol(cat.copernic.backendProjecte3.enums.UserRole.CLIENT);

        usuariRepository.save(client);
    }
   
}
