package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.config.PasswordHasher;
import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.LoginRequest;
import cat.copernic.backendProjecte3.entities.LoginResponse;
import cat.copernic.backendProjecte3.entities.Usuari;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.service.EmailService;
import cat.copernic.backendProjecte3.service.UserLogic;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserLogic userLogic;

    private final EmailService emailService;

    public AuthController(EmailService emailService) {
        this.emailService = emailService;
    }

    // =================== RECUPERAR CONTRASEÑA ===================
  @PostMapping("/recover-password")
public ResponseEntity<?> recoverPassword(@RequestBody Map<String, String> request) {
    String email = request.get("email");
    if (email == null || email.isEmpty()) {
        return ResponseEntity.badRequest().body(Map.of("message", "Email requerido"));
    }

    try {
        Optional<Usuari> usuariOpt = userLogic.buscarUsuarioPorEmail(email);
        if (usuariOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body(Map.of("message", "Usuario no encontrado"));
        }

        Usuari usuari = usuariOpt.get();

        // Generar código de 6 dígitos
        String code = String.valueOf((int)(Math.random() * 900000) + 100000);
        usuari.setResetCode(code);
        usuari.setResetCodeCreatedAt(LocalDateTime.now()); // Guardamos el momento de creación

        
        usuari.setResetCodeCreatedAt(LocalDateTime.now());
        
        userLogic.saveClient((Client) usuari);

        // Enviar email con código
        emailService.sendRecoveryEmail(email, code);

        return ResponseEntity.ok(Map.of("message", "Código de recuperación enviado al email"));

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(Map.of("message", "Error al generar código de recuperación: " + e.getMessage()));
    }
}

// =================== RESETEAR CONTRASEÑA ===================
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
    String email = request.get("email");
    String code = request.get("code");
    String newPassword = request.get("newPassword");

    if (email == null || code == null || newPassword == null ||
        email.isEmpty() || code.isEmpty() || newPassword.isEmpty()) {
        return ResponseEntity.badRequest().body(Map.of("message", "Todos los campos son obligatorios"));
    }

    try {
        Optional<Usuari> usuariOpt = userLogic.buscarUsuarioPorEmail(email);
        if (usuariOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body(Map.of("message", "Usuario no encontrado"));
        }

        Usuari usuari = usuariOpt.get();

        // 🔹 Comprobar caducidad (15 minutos)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime codeTime = usuari.getResetCodeCreatedAt();
        if (codeTime == null || now.isAfter(codeTime.plusMinutes(15))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(Map.of("message", "Código caducado"));
        }

        // 🔹 Comprobar que el código coincide
        if (!code.equals(usuari.getResetCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(Map.of("message", "Código incorrecto"));
        }

        // 🔹 Hashear la nueva contraseña
        usuari.setPassword(PasswordHasher.encode(newPassword));

        // 🔹 Limpiar código y fecha para que no se pueda reutilizar
        usuari.setResetCode(null);
        usuari.setResetCodeCreatedAt(null);

        userLogic.saveClient((Client) usuari);

        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada correctamente"));

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(Map.of("message", "Error al actualizar contraseña: " + e.getMessage()));
    }
}

    // =================== LOGIN ===================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Optional<UserRole> rol = userLogic.login(
                    request.getEmail().trim().toLowerCase(),
                    request.getPassword()
            );

            String token = request.getEmail().trim().toLowerCase() + ":" + rol.get().name();
            return ResponseEntity.ok(new LoginResponse(token, rol.get().name()));

        } catch (AccesDenegatException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Email o contraseña incorrecta"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Error inesperado"));
        }
    }

    // =================== GET PROFILE ===================
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        try {
            String email = token.replace("Bearer ", "").split(":")[0];

            return userLogic.buscarUsuarioPorEmail(email)
                    .<ResponseEntity<?>>map(user -> ResponseEntity.ok(user))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Usuario no encontrado")));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Error al obtener perfil"));
        }
    }

    // =================== UPDATE PROFILE ===================
    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProfile(
            @RequestPart("email") String email,
            @RequestPart("nomComplet") String nomComplet,
            @RequestPart("dni") String dni,
            @RequestPart(value = "password", required = false) String password,
            @RequestPart("tipusLlicencia") String tipusLlicencia,
            @RequestPart("dataCaducitatDocument") String dataCaducitatDocumentStr,
            @RequestPart("dataCaducitatLlicencia") String dataCaducitatLlicenciaStr,
            @RequestPart("numeroTargetaCredit") String numeroTargetaCredit,
            @RequestPart("adreca") String adreca,
            @RequestPart("nacionalitat") String nacionalitat,
            @RequestPart(value = "fotoDocument", required = false) MultipartFile fotoDocument,
            @RequestPart(value = "fotoLlicencia", required = false) MultipartFile fotoLlicencia,
            @RequestPart(value = "fotoUsuari", required = false) MultipartFile fotoUsuari
    ) {
        try {
            LocalDate dataDoc = LocalDate.parse(dataCaducitatDocumentStr);
            LocalDate dataLic = LocalDate.parse(dataCaducitatLlicenciaStr);

            Client client = (Client) userLogic.buscarUsuarioPorEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            client.setNomComplet(nomComplet);
            client.setDni(dni);
            client.setTipusLlicencia(tipusLlicencia);
            client.setDataCaducitatDocument(dataDoc);
            client.setDataCaducitatLlicencia(dataLic);
            client.setNumeroTargetaCredit(numeroTargetaCredit);
            client.setAdreca(adreca);
            client.setNacionalitat(nacionalitat);

            if (password != null && !password.trim().isEmpty() && !password.equals("null")) {
                 client.setPassword(PasswordHasher.encode(password));
            }

            if (fotoDocument != null && !fotoDocument.isEmpty()) client.setFotoDocument(fotoDocument.getBytes());
            if (fotoLlicencia != null && !fotoLlicencia.isEmpty()) client.setFotoLlicencia(fotoLlicencia.getBytes());
            if (fotoUsuari != null && !fotoUsuari.isEmpty()) client.setFotoUsuari(fotoUsuari.getBytes());

            userLogic.saveClient(client);
            return ResponseEntity.ok(client);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Error: " + e.getMessage()));
        }
    }
    // =================== REGISTER ===================
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> register(
            @RequestPart("email") String email,
            @RequestPart("nomComplet") String nomComplet,
            @RequestPart("dni") String dni,
            @RequestPart("password") String password,
            @RequestPart("tipusLlicencia") String tipusLlicencia,
            @RequestPart("dataCaducitatDocument") String dataCaducitatDocumentStr,
            @RequestPart("dataCaducitatLlicencia") String dataCaducitatLlicenciaStr,
            @RequestPart("numeroTargetaCredit") String numeroTargetaCredit,
            @RequestPart("adreca") String adreca,
            @RequestPart("nacionalitat") String nacionalitat,
            @RequestPart(value = "fotoDocument", required = false) MultipartFile fotoDocument,
            @RequestPart(value = "fotoLlicencia", required = false) MultipartFile fotoLlicencia,
            @RequestPart(value = "fotoUsuari", required = false) MultipartFile fotoUsuari
    ) {
        try {
            // Verificar si el usuario ya existe
            if (userLogic.buscarUsuarioPorEmail(email).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "El email ya está registrado"));
            }

            // Crear instancia de Client
            Client client = new Client();
            client.setEmail(email.trim().toLowerCase());
            client.setNomComplet(nomComplet);
            client.setDni(dni);
            client.setPassword(PasswordHasher.encode(password)); // ¡Hashear siempre!
            client.setTipusLlicencia(tipusLlicencia);
            client.setDataCaducitatDocument(LocalDate.parse(dataCaducitatDocumentStr));
            client.setDataCaducitatLlicencia(LocalDate.parse(dataCaducitatLlicenciaStr));
            client.setNumeroTargetaCredit(numeroTargetaCredit);
            client.setAdreca(adreca);
            client.setNacionalitat(nacionalitat);
            client.setRol(UserRole.CLIENT); // Rol por defecto

            // Procesar imágenes si vienen
            if (fotoDocument != null && !fotoDocument.isEmpty()) client.setFotoDocument(fotoDocument.getBytes());
            if (fotoLlicencia != null && !fotoLlicencia.isEmpty()) client.setFotoLlicencia(fotoLlicencia.getBytes());
            if (fotoUsuari != null && !fotoUsuari.isEmpty()) client.setFotoUsuari(fotoUsuari.getBytes());

            userLogic.saveClient(client);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Usuario registrado correctamente"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error en el registro: " + e.getMessage()));
        }
    }
}