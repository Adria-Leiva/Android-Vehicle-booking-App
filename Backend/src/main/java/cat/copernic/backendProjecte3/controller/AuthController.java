package cat.copernic.backendProjecte3.controller;

import cat.copernic.backendProjecte3.entities.Client;
import cat.copernic.backendProjecte3.entities.LoginRequest;
import cat.copernic.backendProjecte3.entities.LoginResponse;
import cat.copernic.backendProjecte3.service.UserLogic;
import cat.copernic.backendProjecte3.enums.UserRole;
import cat.copernic.backendProjecte3.exceptions.AccesDenegatException;
import cat.copernic.backendProjecte3.service.EmailService;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserLogic userLogic;
    private final EmailService emailService;

    public AuthController(EmailService emailService) {
        this.emailService = emailService;
    }
    
     @PostMapping("/recover-password")
public ResponseEntity<String> recoverPassword(@RequestBody Map<String, String> request) {
    String email = request.get("email");
    if (email == null || email.isEmpty()) {
        return ResponseEntity.badRequest().body("Email requerido");
    }

    String token = UUID.randomUUID().toString();
    emailService.sendRecoveryEmail(email, token);

    return ResponseEntity.ok("Correo de recuperación enviado a " + email);
}
@GetMapping("/recover-password")
public String testRecoverPassword() {
    return "Usa POST para enviar email de recuperación";
}
    // ================= 1️⃣ REGISTRO =================
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> register(
            @RequestPart("email") String email,
            @RequestPart("password") String password,
            @RequestPart("nomComplet") String nomComplet,
            @RequestPart("dni") String dni,
            @RequestPart("adreca") String adreca,
            @RequestPart("nacionalitat") String nacionalitat,
            @RequestPart("tipusLlicencia") String tipusLlicencia,
            @RequestPart("dataCaducitatDocument") String dataDocStr,
            @RequestPart("dataCaducitatLlicencia") String dataLicStr,
            @RequestPart("numeroTargetaCredit") String tarjeta,
            @RequestPart(value = "fotoDocument", required = false) MultipartFile fotoDoc,
            @RequestPart(value = "fotoLlicencia", required = false) MultipartFile fotoLic,
            @RequestPart(value = "fotoUsuari", required = false) MultipartFile fotoUsu
    ) {
        try {
            if (userLogic.buscarUsuarioPorEmail(email).isPresent()) {
                return ResponseEntity.badRequest().body("El email ya está registrado");
            }

            Client nouClient = new Client();
            nouClient.setEmail(email.trim().toLowerCase());
            nouClient.setPassword(password); // Se hasheará en UserLogic
            nouClient.setNomComplet(nomComplet);
            nouClient.setDni(dni);
            nouClient.setAdreca(adreca);
            nouClient.setNacionalitat(nacionalitat);
            nouClient.setTipusLlicencia(tipusLlicencia);
            nouClient.setDataCaducitatDocument(LocalDate.parse(dataDocStr));
            nouClient.setDataCaducitatLlicencia(LocalDate.parse(dataLicStr));
            nouClient.setNumeroTargetaCredit(tarjeta);

            if (fotoDoc != null && !fotoDoc.isEmpty()) nouClient.setFotoDocument(fotoDoc.getBytes());
            if (fotoLic != null && !fotoLic.isEmpty()) nouClient.setFotoLlicencia(fotoLic.getBytes());
            if (fotoUsu != null && !fotoUsu.isEmpty()) nouClient.setFotoUsuari(fotoUsu.getBytes());

            userLogic.saveClient(nouClient);
            return ResponseEntity.status(HttpStatus.CREATED).body("Registro completado con éxito");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error en registro: " + e.getMessage());
        }
    }

    // ================= 2️⃣ LOGIN =================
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
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email o contraseña incorrecta");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error inesperado");
        }
    }

    // ================= 3️⃣ GET PROFILE =================
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        try {
            String email = token.replace("Bearer ", "").split(":")[0];

            return userLogic.buscarUsuarioPorEmail(email)
                    .<ResponseEntity<?>>map(user -> ResponseEntity.ok(user))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al obtener perfil");
        }
    }

    // ================= 4️⃣ UPDATE PROFILE =================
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
                client.setPassword(password); // Se hasheará en UserLogic
            }

            if (fotoDocument != null && !fotoDocument.isEmpty()) client.setFotoDocument(fotoDocument.getBytes());
            if (fotoLlicencia != null && !fotoLlicencia.isEmpty()) client.setFotoLlicencia(fotoLlicencia.getBytes());
            if (fotoUsuari != null && !fotoUsuari.isEmpty()) client.setFotoUsuari(fotoUsuari.getBytes());

            userLogic.saveClient(client);
            return ResponseEntity.ok(client);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}