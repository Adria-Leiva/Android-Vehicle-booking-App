/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.service.UserLogic;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserLogic userLogic;

    // DTO para login
    @lombok.Data
    public static class LoginRequest {

        private String email;
        private String password;
    }

    // DTO para respuesta
    @lombok.Data
    public static class LoginResponse {

        private String token;
        private String role;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            UserRole role = userLogic.login(request.getEmail(), request.getPassword())
                    .orElse(UserRole.NONE);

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
        return ResponseEntity.ok().build();
    }

    // ---------------- REGISTER ----------------
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestParam String nomComplet,
            @RequestParam String dni,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String tipusLlicencia,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCaducitatDocument,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCaducitatLlicencia,
            @RequestParam String numeroTargetaCredit,
            @RequestParam String adreca,
            @RequestParam String nacionalitat,
            @RequestParam(required = false) MultipartFile fotoDocument,
            @RequestParam(required = false) MultipartFile fotoLlicencia,
            @RequestParam(required = false) MultipartFile fotoUsuari
    ) {
        try {
            // --- Validaciones de campos obligatorios ---
            if (nomComplet == null || nomComplet.isBlank()) {
                throw new RuntimeException("Nom complet obligatori");
            }
            if (dni == null || !dni.matches("\\d{8}[A-Za-z]")) {
                throw new RuntimeException("DNI inválido");
            }
            if (email == null || email.isBlank()) {
                throw new RuntimeException("Email obligatori");
            }
            if (password == null || password.isBlank()) {
                throw new RuntimeException("Password obligatori");
            }
            if (tipusLlicencia == null || tipusLlicencia.isBlank()) {
                throw new RuntimeException("Tipus de llicencia obligatori");
            }
            if (dataCaducitatDocument == null) {
                throw new RuntimeException("Data caducitat document obligatori");
            }
            if (dataCaducitatLlicencia == null) {
                throw new RuntimeException("Data caducitat llicencia obligatori");
            }
            if (numeroTargetaCredit == null || numeroTargetaCredit.isBlank()) {
                throw new RuntimeException("Número targeta obligatori");
            }
            if (adreca == null || adreca.isBlank()) {
                throw new RuntimeException("Adreça obligatori");
            }
            if (nacionalitat == null || nacionalitat.isBlank()) {
                throw new RuntimeException("Nacionalitat obligatori");
            }
            // --- Crear objeto Client ---
            Client client = new Client();
            client.setNomComplet(nomComplet);
            client.setDni(dni);
            client.setEmail(email);
            client.setPassword(password);
            client.setTipusLlicencia(tipusLlicencia);
            client.setDataCaducitatDocument(dataCaducitatDocument);
            client.setDataCaducitatLlicencia(dataCaducitatLlicencia);
            client.setNumeroTargetaCredit(numeroTargetaCredit);
            client.setAdreca(adreca);
            client.setNacionalitat(nacionalitat);

            // --- Fotos opcionales ---
            if (fotoDocument != null) {
                client.setFotoDocument(fotoDocument.getBytes());
            }
            if (fotoLlicencia != null) {
                client.setFotoLlicencia(fotoLlicencia.getBytes());
            }
            if (fotoUsuari != null) {
                client.setFotoUsuari(fotoUsuari.getBytes());
            }

            // --- Guardar en BD ---
            userLogic.saveClient(client);

            return ResponseEntity.ok("Usuario registrado correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al registrar: " + e.getMessage());
        }
    }
}
