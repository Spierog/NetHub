package redprofesional.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notificacion {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String mensaje;
    private LocalDateTime fecha;
    private boolean leida;

    public Notificacion(String mensaje) {
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
        this.leida = false;
    }

    public String getMensaje() { return mensaje; }
    public LocalDateTime getFecha() { return fecha; }
    public boolean isLeida() { return leida; }
    public void marcarLeida() { this.leida = true; }

    @Override
    public String toString() {
        String estado = leida ? "[Leída]" : "[Nueva]";
        return estado + " " + fecha.format(FORMATO) + " - " + mensaje;
    }
}
