package ClasesBase;

import java.time.LocalDate;

public class Compra {
	private int id;
    private String usuarioId;
    private String eventoId;
    private String nombreEvento;
    private LocalDate fechaEvento;
    private String recinto;
    private String nombre;
    private TipoEntrada tipoEntrada;
    private int cantidad;

    public Compra(int id, String usuarioId, String eventoId, String nombreEvento, LocalDate fechaEvento, String recinto, String nombre, TipoEntrada tipoEntrada, int cantidad) {

        this.id = id;
        this.usuarioId = usuarioId;
        this.eventoId = eventoId;
        this.nombreEvento = nombreEvento;
        this.fechaEvento = fechaEvento;
        this.recinto = recinto;
        this.nombre = nombre;
        this.tipoEntrada = tipoEntrada;
        this.cantidad = cantidad;
    }

    public int getId() {
        return id;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getEventoId() {
        return eventoId;
    }

    public String getNombreEvento() {
        return nombreEvento;
    }
    
    public LocalDate getFechaEvento() {
        return fechaEvento;
    }

    public String getRecinto() {
        return recinto;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoEntrada getTipoEntrada() {
        return tipoEntrada;
    }

    public int getCantidad() {
        return cantidad;
    }

	@Override
	public String toString() {
		return "Compra [id=" + id + ", usuarioId=" + usuarioId + ", eventoId=" + eventoId + ", nombreEvento="
				+ nombreEvento + ", fechaEvento=" + fechaEvento + ", recinto=" + recinto + ", nombre=" + nombre
				+ ", tipoEntrada=" + tipoEntrada + ", cantidad=" + cantidad + "]";
	}
    
    

}
