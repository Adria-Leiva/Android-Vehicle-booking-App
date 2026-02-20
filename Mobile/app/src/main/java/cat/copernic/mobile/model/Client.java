package cat.copernic.mobile.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Client extends Usuari{

    // --- Datos Personales ---


    private String dni;

    private String adreca;

    private String carnetConduir;

    private String numeroTargetaCredit;

    private List<Reserva> reservas = new ArrayList<>();

    public Client() { super(); }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getAdreca() {
        return adreca;
    }

    public void setAdreca(String adreca) {
        this.adreca = adreca;
    }

    public String getCarnetConduir() {
        return carnetConduir;
    }

    public void setCarnetConduir(String carnetConduir) {
        this.carnetConduir = carnetConduir;
    }

    public String getNumeroTargetaCredit() {
        return numeroTargetaCredit;
    }

    public void setNumeroTargetaCredit(String numeroTargetaCredit) {
        this.numeroTargetaCredit = numeroTargetaCredit;
    }


    public List<Reserva> getReservas() {
        return reservas;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 97 * hash + Objects.hashCode(this.dni);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Client other = (Client) obj;
        return Objects.equals(this.dni, other.dni);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Client{");
        sb.append("dni=").append(dni);
        sb.append(", adreca=").append(adreca);
        sb.append(", carnetConduir=").append(carnetConduir);
        sb.append(", numeroTargetaCredit=").append(numeroTargetaCredit);

        sb.append(", reservas=").append(reservas);
        sb.append('}');
        return sb.toString();
    }
}
