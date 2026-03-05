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

    // --- NUEVO MÉTODO: Necesario para que el Controller encuentre al usuario ---
    public Optional<Usuari> buscarUsuarioPorEmail(String email) {
        return usuariRepository.findByEmail(email);
    }

public Optional<UserRole> login(String email, String rawPassword) throws AccesDenegatException {
    System.out.println("Intentando login para: " + email);
    
    Usuari user = usuariRepository.findByEmail(email)
            .orElseThrow(() -> {
                System.out.println("ERROR: El email no existe en la BD");
                return new AccesDenegatException("Usuari no existeix");
            });

    System.out.println("Usuario encontrado. Password en BD: " + user.getPassword());
    System.out.println("Password recibida (raw): " + rawPassword);

    if (PasswordHasher.check(rawPassword, user.getPassword())) {
        System.out.println("LOGIN OK");
        return Optional.of(user.getRol());
    } else {
        System.out.println("ERROR: La contraseña no coincide");
        throw new AccesDenegatException("Bad Password");
    }
}

    public void saveClient(Client client) {
        // Obtenemos el usuario actual de la BD para comparar contraseñas
        Optional<Usuari> existingUser = usuariRepository.findByEmail(client.getEmail());

        if (existingUser.isPresent()) {
            // LÓGICA DE ACTUALIZACIÓN
            String currentPasswordHash = existingUser.get().getPassword();
            
            // Solo hasheamos si la contraseña ha cambiado o es nueva
            // Si el cliente envía la misma contraseña (ya hasheada) o una nueva en texto plano
            if (!client.getPassword().equals(currentPasswordHash)) {
                client.setPassword(PasswordHasher.encode(client.getPassword()));
            }
        } else {
            // LÓGICA DE REGISTRO NUEVO
            client.setPassword(PasswordHasher.encode(client.getPassword()));
        }

        client.setRol(UserRole.CLIENT);
        usuariRepository.save(client);
    }
    
    public Optional<UserRole> getRole(String email) throws AccesDenegatException {
        Usuari user = usuariRepository.findByEmail(email)
                .orElseThrow(() -> new AccesDenegatException("Usuari no existeix"));
        return Optional.of(user.getRol());
    }
    
}