package cat.copernic.backendProjecte3.entities;

public class ReservaResponseDTO {
    private Long idReserva;

    public ReservaResponseDTO(Long idReserva) {
        this.idReserva = idReserva;
    }

    public Long getIdReserva() { return idReserva; }
    public void setIdReserva(Long idReserva) { this.idReserva = idReserva; }
}
