/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.entities;

import cat.copernic.backendProjecte3.enums.Reputacio;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "client")
@PrimaryKeyJoinColumn(name = "client_email")
public class Client extends Usuari {

    @NotBlank(message = "DNI obligatorio")
    @Pattern(regexp = "^[0-9]{8}[A-Z]$", message = "DNI no válido. Debe tener 8 números y 1 letra mayúscula.")
    @Column(nullable = false, length = 9)
    private String dni;

    @NotBlank(message = "Dirección obligatoria")
    private String adreca;

    @NotBlank(message = "Tipo de licencia obligatorio")
    private String tipusLlicencia;

  

    @NotBlank(message = "Número de tarjeta de crédito obligatorio")
    private String numeroTargetaCredit;

    @NotBlank(message = "Nacionalidad obligatoria")
    private String nacionalitat;

    @NotNull(message = "Fecha de caducidad del documento obligatoria")
    private LocalDate dataCaducitatDocument;

    @NotNull(message = "Fecha de caducidad de la licencia obligatoria")
    private LocalDate dataCaducitatLlicencia;

    @Lob
    private byte[] fotoDocument;   // opcional

    @Lob
    private byte[] fotoLlicencia;  // opcional

    @Lob
    private byte[] fotoUsuari;     // opcional

    public Client() { super(); }

    // Getters y setters...
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getNumeroTargetaCredit() { return numeroTargetaCredit; }
    public void setNumeroTargetaCredit(String numeroTargetaCredit) { this.numeroTargetaCredit = numeroTargetaCredit; }

    public String getNacionalitat() { return nacionalitat; }
    public void setNacionalitat(String nacionalitat) { this.nacionalitat = nacionalitat; }

    public String getTipusLlicencia() { return tipusLlicencia; }
    public void setTipusLlicencia(String tipusLlicencia) { this.tipusLlicencia = tipusLlicencia; }

    public LocalDate getDataCaducitatDocument() { return dataCaducitatDocument; }
    public void setDataCaducitatDocument(LocalDate dataCaducitatDocument) { this.dataCaducitatDocument = dataCaducitatDocument; }

    public LocalDate getDataCaducitatLlicencia() { return dataCaducitatLlicencia; }
    public void setDataCaducitatLlicencia(LocalDate dataCaducitatLlicencia) { this.dataCaducitatLlicencia = dataCaducitatLlicencia; }

    public byte[] getFotoDocument() { return fotoDocument; }
    public void setFotoDocument(byte[] fotoDocument) { this.fotoDocument = fotoDocument; }

    public byte[] getFotoLlicencia() { return fotoLlicencia; }
    public void setFotoLlicencia(byte[] fotoLlicencia) { this.fotoLlicencia = fotoLlicencia; }

    public byte[] getFotoUsuari() { return fotoUsuari; }
    public void setFotoUsuari(byte[] fotoUsuari) { this.fotoUsuari = fotoUsuari; }

    // --- hashCode, equals, toString ---
    @Override
    public int hashCode() { return Objects.hash(dni); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Client other = (Client) obj;
        return Objects.equals(dni, other.dni);
    }

    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Client{");
        sb.append("dni=").append(dni);
        sb.append(", adreca=").append(adreca);
        sb.append(", numeroTargetaCredit=").append(numeroTargetaCredit);
        sb.append('}');
        return sb.toString();
    }
}

