/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendProjecte3.entities;

import cat.copernic.backendProjecte3.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author manel
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "usuari")
public class Usuari {

    @NotBlank(message = "Nombre completo obligatorio")
    @Column(length = 100, nullable = false)
    private String nomComplet;

    @Id
    @NotBlank(message = "Email obligatorio")
    @Column(length = 100, nullable = false)
    private String email;

    @NotBlank(message = "Password obligatorio")
    @Column(length = 255, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole rol = UserRole.NONE;

    @Column(length = 6)
    private String resetCode; 
    
    private LocalDateTime resetCodeCreatedAt; 

    public Usuari() {
    }

    public Usuari(String email) {
        this.email = email;
    }

    // Getters y setters comunes
    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRol() {
        return rol;
    }

    public void setRol(UserRole rol) {
        this.rol = rol;
    }

    public String getResetCode() {
        return resetCode;
    }

    public void setResetCode(String resetCode) {
        this.resetCode = resetCode;
    }

    public LocalDateTime getResetCodeCreatedAt() {
        return resetCodeCreatedAt;
    }

    public void setResetCodeCreatedAt(LocalDateTime resetCodeCreatedAt) {
        this.resetCodeCreatedAt = resetCodeCreatedAt;
    }

    // equals y hashCode basados en email
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Usuari usuari = (Usuari) o;
        return Objects.equals(email, usuari.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Usuari{");
        sb.append("Nom Complet=").append(nomComplet);
        sb.append("email=").append(email);
        sb.append(", password=").append(password);
        sb.append(", rol=").append(rol);
        sb.append('}');
        return sb.toString();
    }
}
