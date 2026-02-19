package cat.copernic.mobile.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Usuari{


    private String email;


    private String password;


    private UserRole rol = UserRole.NONE;

    // Constructor con campos
    public Usuari(String email) {
        this.email = email;
    }

    public Usuari() {}

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }


    public List<UserRole> getAuthorities() {

        List<UserRole> roles = new ArrayList<>();

        roles.add(this.getRol());

        return roles;
    }

    public String getPassword() {
        return this.password;
    }

    public String getUsername() {
        return this.email;
    }

    public UserRole getRol() {
        return rol;
    }

    public void setRol(UserRole rol) {
        this.rol = rol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuari usuari = (Usuari) o;
        return Objects.equals(email, usuari.email);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Usuari{");
        sb.append("email=").append(email);
        sb.append(", password=").append(password);
        sb.append(", rol=").append(rol);
        sb.append('}');
        return sb.toString();
    }
}

