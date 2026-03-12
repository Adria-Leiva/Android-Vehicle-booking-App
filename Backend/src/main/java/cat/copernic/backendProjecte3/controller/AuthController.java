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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controlador REST per a l'autenticació i gestió de perfils d'usuaris.
 * <p>
 * Proporciona endpoints per:
 * <ul>
 *     <li>Registre de clients</li>
 *     <li>Login</li>
 *     <li>Recuperació i restabliment de contrasenya</li>
 *     <li>Consulta i actualització del perfil</li>
 * </ul>
 * Aquest controlador utilitza {@link UserLogic} per a la lògica de negoci i {@link EmailService} per enviar correus electrònics.
 * </p>
 * 
 * @author rbn31
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserLogic userLogic;

    private final EmailService emailService;

    /**
     * Constructor amb injecció del servei d'email.
     * 
     * @param emailService Servei per enviar correus electrònics.
     */
    public AuthController(EmailService emailService) {
        this.emailService = emailService;
    }

    // =================== RECUPERAR CONTRASENYA ===================
    @PostMapping("/recover-password")
    public ResponseEntity<?> recoverPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email requerit"));
        }

        try {
            Optional<Usuari> usuariOpt = userLogic.buscarUsuarioPorEmail(email);
            if (usuariOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                     .body(Map.of("message", "Usuari no trobat"));
            }

            Usuari usuari = usuariOpt.get();

            // Generar codi de 6 dígits
            String code = String.valueOf((int)(Math.random() * 900000) + 100000);
            usuari.setResetCode(code);
            usuari.setResetCodeCreatedAt(LocalDateTime.now());

            userLogic.saveClient((Client) usuari);

            // Enviar email amb codi
            emailService.sendRecoveryEmail(email, code);

            return ResponseEntity.ok(Map.of("message", "Codi de recuperació enviat per email"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("message", "Error generant el codi de recuperació: " + e.getMessage()));
        }
    }

    // =================== RESETEJAR CONTRASENYA ===================
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");
        String newPassword = request.get("newPassword");

        if (email == null || code == null || newPassword == null ||
            email.isEmpty() || code.isEmpty() || newPassword.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tots els camps són obligatoris"));
        }

        try {
            Optional<Usuari> usuariOpt = userLogic.buscarUsuarioPorEmail(email);
            if (usuariOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                     .body(Map.of("message", "Usuari no trobat"));
            }

            Usuari usuari = usuariOpt.get();

            // Comprovar caducitat (15 minuts)
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime codeTime = usuari.getResetCodeCreatedAt();
            if (codeTime == null || now.isAfter(codeTime.plusMinutes(15))) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                     .body(Map.of("message", "Codi caducat"));
            }

            // Comprovar que el codi coincideix
            if (!code.equals(usuari.getResetCode())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                     .body(Map.of("message", "Codi incorrecte"));
            }

            // Hashear nova contrasenya
            usuari.setPassword(PasswordHasher.encode(newPassword));

            // Netejar codi i data per evitar reutilització
            usuari.setResetCode(null);
            usuari.setResetCodeCreatedAt(null);

            userLogic.saveClient((Client) usuari);

            return ResponseEntity.ok(Map.of("message", "Contrasenya actualitzada correctament"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("message", "Error actualitzant la contrasenya: " + e.getMessage()));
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
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Email o contrasenya incorrecta"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Error inesperat"));
        }
    }

    // =================== OBTENIR PERFIL ===================
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        try {
            String email = token.replace("Bearer ", "").split(":")[0];

            return userLogic.buscarUsuarioPorEmail(email)
                    .<ResponseEntity<?>>map(user -> ResponseEntity.ok(user))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Usuari no trobat")));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Error obtenint el perfil"));
        }
    }

    // =================== ACTUALITZAR PERFIL ===================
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
                    .orElseThrow(() -> new RuntimeException("Usuari no trobat"));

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

    // =================== REGISTRE ===================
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
            if (userLogic.buscarUsuarioPorEmail(email).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "L'email ja està registrat"));
            }

            Client client = new Client();
            client.setEmail(email.trim().toLowerCase());
            client.setNomComplet(nomComplet);
            client.setDni(dni);
            client.setPassword(PasswordHasher.encode(password));
            client.setTipusLlicencia(tipusLlicencia);
            client.setDataCaducitatDocument(LocalDate.parse(dataCaducitatDocumentStr));
            client.setDataCaducitatLlicencia(LocalDate.parse(dataCaducitatLlicenciaStr));
            client.setNumeroTargetaCredit(numeroTargetaCredit);
            client.setAdreca(adreca);
            client.setNacionalitat(nacionalitat);
            client.setRol(UserRole.CLIENT);

            if (fotoDocument != null && !fotoDocument.isEmpty()) client.setFotoDocument(fotoDocument.getBytes());
            if (fotoLlicencia != null && !fotoLlicencia.isEmpty()) client.setFotoLlicencia(fotoLlicencia.getBytes());
            if (fotoUsuari != null && !fotoUsuari.isEmpty()) client.setFotoUsuari(fotoUsuari.getBytes());

            userLogic.saveClient(client);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Usuari registrat correctament"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error en el registre: " + e.getMessage()));
        }
    }
}