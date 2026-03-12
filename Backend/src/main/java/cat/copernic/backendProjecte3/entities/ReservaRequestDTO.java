package cat.copernic.backendProjecte3.entities;


import java.time.LocalDate;

public class ReservaRequestDTO {
    private String emailClient;
    private String matricula;
    private LocalDate inici;
    private LocalDate fi;
    private String userName;

    // Getters y Setters
    public String getEmailClient() { return emailClient; }
    public void setEmailClient(String emailClient) { this.emailClient = emailClient; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public LocalDate getInici() { return inici; }
    public void setInici(LocalDate inici) { this.inici = inici; }

    public LocalDate getFi() { return fi; }
    public void setFi(LocalDate fi) { this.fi = fi; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
