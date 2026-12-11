package GUI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.swing.table.AbstractTableModel;

import ClasesBase.Evento;

public class ModeloTablaEventos extends AbstractTableModel {
	
	private static final long serialVersionUID = 1L;
	private ArrayList<Evento> eventos;
	private Map<String, Integer> entradasPorEvento = new HashMap<>();
	private String[] columnas = {"ID", "Nombre", "Fecha", "Tipo", "Venue", "Entradas"};
	
	// Constructor
	public ModeloTablaEventos(ArrayList<Evento> eventos, Map<String, Integer> entradasPorEvento) {
	    this.eventos = eventos;
	    this.entradasPorEvento = (entradasPorEvento != null) ? entradasPorEvento : new HashMap<>();
	}
	
	// Método para añadir evento junto con su número de entradas
	public void anadirEvento(Evento evento, int entradas) {
		eventos.add(evento);
		entradasPorEvento.put(evento.getId(), entradas);
		fireTableDataChanged();
	}
	
	// Obtener las entradas de un evento
	public int getEntradas(String idEvento) {
	    return entradasPorEvento.getOrDefault(idEvento, 0);
	}

	// Actualizar el número de entradas
	public void actualizarEntradas(String idEvento, int nuevasEntradas) {
	    entradasPorEvento.put(idEvento, nuevasEntradas);
	    fireTableDataChanged();
	}

	@Override
	public int getRowCount() {
		return eventos.size();
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
	    Evento evento = eventos.get(rowIndex);
	    switch (columnIndex) {
	    case 0:
	        return evento.getId();
	    case 1:
	        return evento.getNombre();
	    case 2:
	        return evento.getFecha();
	    case 3:
	        return evento.getTipo();
	    case 4:
	        return evento.getVenue().getNombre();
	    case 5:
	    	return entradasPorEvento.getOrDefault(evento.getId(), 0);
	    default:
	        return null;
	    }
	}

	@Override
	public String getColumnName(int column) {
		return columnas[column];
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex) {
		return false;
	}
	
	

}
