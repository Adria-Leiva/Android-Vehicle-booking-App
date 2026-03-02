/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.controller;


import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.service.UserLogic;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserLogic userLogic;

    // DTO para login
    @Data
    public static class LoginRequest {
        private String email;
        private String password;
    }

    // DTO para respuesta
    @Data
    public static class LoginResponse {
        private String token; // simularemos token con email + rol
        private String role;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            UserRole role = userLogic.login(request.email, request.password)
                    .orElse(UserRole.NONE);

            // Generamos un token ficticio (por simplicidad)
            String token = request.getEmail() + ":" + role.name();

            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setRole(role.name());

            return ResponseEntity.ok(response);
        } catch (AccesDenegatException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // Con token real borraríamos sesión, pero aquí solo devolvemos 200
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/register")
public ResponseEntity<?> register(
        @RequestParam String nomComplet,
        @RequestParam String dni,
        @RequestParam(required = false) String adreca,
        @RequestParam(required = false) String nacionalitat,
        @RequestParam(required = false) String tipusLlicencia,
        @RequestParam(required = false) String carnetConduir,
        @RequestParam(required = false) String numeroTargetaCredit,
        @RequestParam String email,
        @RequestParam String password,
        @RequestParam(required = false) MultipartFile fotoDocument,
        @RequestParam(required = false) MultipartFile fotoLlicencia,
        @RequestParam(required = false) MultipartFile fotoUsuari,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCaducitatDocument,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCaducitatLlicencia
) {
    try {
        Client client = new Client();
        client.setEmail(email);
        client.setPassword(password);
        client.setDni(dni);
        client.setAdreca(adreca);
        client.setNacionalitat(nacionalitat);
        client.setTipusLlicencia(tipusLlicencia);
        client.setCarnetConduir(carnetConduir);
        client.setNumeroTargetaCredit(numeroTargetaCredit);
        client.setDataCaducitatDocument(dataCaducitatDocument);
        client.setDataCaducitatLlicencia(dataCaducitatLlicencia);

        if (fotoDocument != null) client.setFotoDocument(fotoDocument.getBytes());
        if (fotoLlicencia != null) client.setFotoLlicencia(fotoLlicencia.getBytes());
        if (fotoUsuari != null) client.setFotoUsuari(fotoUsuari.getBytes());

        userLogic.saveClient(client);

        return ResponseEntity.ok("Usuari registrat correctament");
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Error al registrar: " + e.getMessage());
    }
}
}