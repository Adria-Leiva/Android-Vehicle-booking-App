/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.service.UserLogic;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    
}
