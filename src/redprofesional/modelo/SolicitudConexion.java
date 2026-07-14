package redprofesional.modelo;

public class SolicitudConexion {

    private Usuario emisor;
    private Usuario receptor;

    public SolicitudConexion(Usuario emisor, Usuario receptor) {
        this.emisor = emisor;
        this.receptor = receptor;
    }

    public Usuario getEmisor() { return emisor; }
    public Usuario getReceptor() { return receptor; }

    @Override
    public String toString() {
        return emisor.getUsername() + " -> " + receptor.getUsername();
    }
}
