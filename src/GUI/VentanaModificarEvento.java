package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import ClasesBase.Evento;
import ClasesBase.TipoEvento;
import ClasesBase.Venue;
import jdbc.GestorBD;

public class VentanaModificarEvento extends JFrame{
	
	 public VentanaModificarEvento(Evento evento, ModeloTablaEventos modelo, ArrayList<Evento> eventos) {

	        setTitle("GeTicket - Modificar evento");
	        setSize(500, 400);
	        setLocationRelativeTo(null);
	        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

	        setLayout(new BorderLayout());

	        JLabel titulo = new JLabel("MODIFICAR EVENTO");
	        titulo.setHorizontalAlignment(SwingConstants.CENTER);

	        add(titulo, BorderLayout.NORTH);
	        
	        // Panel con los datos del evento
	        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 10, 10));
	        panelDatos.setPreferredSize(new Dimension(400, 320));

	        // ID
	        panelDatos.add(new JLabel("ID:"));
	        JTextField campoId = new JTextField(evento.getId());
	        campoId.setEditable(false);
	        panelDatos.add(campoId);

	        // Nombre
	        panelDatos.add(new JLabel("Nombre:"));
	        JTextField campoNombre = new JTextField(evento.getNombre());
	        panelDatos.add(campoNombre);

	        // Fecha
	        panelDatos.add(new JLabel("Fecha del evento:"));
	        JPanel panelFecha = new JPanel(new GridLayout(1, 3, 5, 0));
	        JSpinner spinnerDia = new JSpinner(new SpinnerNumberModel(evento.getFecha().getDayOfMonth(), 1, 31, 1));
	        JSpinner spinnerMes = new JSpinner(new SpinnerNumberModel(evento.getFecha().getMonthValue(), 1, 12, 1));
	        JSpinner spinnerAnio = new JSpinner(new SpinnerNumberModel(evento.getFecha().getYear(), 1900, 2100, 1));
	        panelFecha.add(spinnerDia);
	        panelFecha.add(spinnerMes);
	        panelFecha.add(spinnerAnio);
	        panelDatos.add(panelFecha);
	        
	        // Obtener las entradas totales y los precios guardados en SQLite
	        double[] datos = GestorBD.obtenerDatosEntradas(evento.getId());
	        
	        // Entradas
	        panelDatos.add(new JLabel("Numero de entradas:"));
	        JSpinner spinnerEntradas = new JSpinner(new SpinnerNumberModel((int) datos[0], 0, 100000, 10));
			panelDatos.add(spinnerEntradas);
			
			// Precio NORMAL
			panelDatos.add(new JLabel("Precio NORMAL (€):"));
			JSpinner spinnerNormal = new JSpinner(new SpinnerNumberModel(datos[1], 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerNormal);

			// Precio PREMIUM
			panelDatos.add(new JLabel("Precio PREMIUM (€):"));
			JSpinner spinnerPremium = new JSpinner(new SpinnerNumberModel(datos[2], 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerPremium);

			// Precio VIP
			panelDatos.add(new JLabel("Precio VIP (€):"));
			JSpinner spinnerVip = new JSpinner(new SpinnerNumberModel(datos[3], 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerVip);

	        // Tipo
	        panelDatos.add(new JLabel("Tipo:"));
	        JComboBox<TipoEvento> comboTipo = new JComboBox<>(TipoEvento.values());
	        comboTipo.setSelectedItem(evento.getTipo());
	        panelDatos.add(comboTipo);

	        // Centrar el formulario
	        JPanel panelContenedor = new JPanel(new GridBagLayout());
	        panelContenedor.add(panelDatos);
	        
	        // Recinto
	        panelDatos.add(new JLabel("Recinto:"));
	        ArrayList<Venue> venues = GestorBD.obtenerVenues();
	        JComboBox<String> comboRecinto = new JComboBox<>();
	        for (Venue venue : venues) {
	            comboRecinto.addItem(venue.getNombre());
	        }

	        // Selecciona el recinto actual del evento
	        comboRecinto.setSelectedItem(evento.getVenue().getNombre());
	        panelDatos.add(comboRecinto);

	        add(panelContenedor, BorderLayout.CENTER);
	        
	        
	        // Panel de botones
	        JPanel panelBotones = new JPanel(new FlowLayout());
	        JButton botonGuardar = new JButton("GUARDAR CAMBIOS");
	        panelBotones.add(botonGuardar);
	        add(panelBotones, BorderLayout.SOUTH);
	        botonGuardar.addActionListener(new ActionListener() {
				
				@Override
				public void actionPerformed(ActionEvent e) {
					 String nombre = campoNombre.getText().trim();
				        int dia = (Integer) spinnerDia.getValue();
				        int mes = (Integer) spinnerMes.getValue();
				        int anio = (Integer) spinnerAnio.getValue();
				        int entradas = (Integer) spinnerEntradas.getValue();
				        double precioNormal = ((Number) spinnerNormal.getValue()).doubleValue();
				        double precioPremium = ((Number) spinnerPremium.getValue()).doubleValue();
				        double precioVip = ((Number) spinnerVip.getValue()).doubleValue();
				        TipoEvento tipo = (TipoEvento) comboTipo.getSelectedItem();
				        String nombreRecinto = (String) comboRecinto.getSelectedItem();

				        // Comprobar campos vacíos
				        if (nombre.isEmpty()) {
				            JOptionPane.showMessageDialog(null, "Rellena todos los campos");
				            return;
				        }

				        // Buscar el recinto seleccionado
				        Venue recinto = null;

				        for (Venue venue : venues) {
				            if (venue.getNombre().equals(nombreRecinto)) {
				                recinto = venue;
				                break;
				            }
				        }

				        if (recinto == null) {
				            JOptionPane.showMessageDialog(null, "Recinto no encontrado");
				            return;
				        }

				        try {
				        	LocalDate fechaNueva = LocalDate.of(anio, mes, dia);

				         // Crear un evento con los datos modificados
				            Evento eventoModificado = new Evento(
				                    evento.getId(),
				                    nombre,
				                    fechaNueva,
				                    tipo,
				                    recinto
				            );

				            // Guardar los cambios en SQLite
				            if (GestorBD.modificarEvento(eventoModificado, entradas, precioNormal, precioPremium, precioVip)) {

				                // Actualizar el evento de la tabla
				                evento.setNombre(nombre);
				                evento.setFecha(fechaNueva);
				                evento.setTipo(tipo);
				                evento.setVenue(recinto);
				                modelo.fireTableDataChanged();
				                modelo.actualizarEntradas(evento.getId(), GestorBD.obtenerEntradasEventos().getOrDefault(evento.getId(), 0));
				                JOptionPane.showMessageDialog(null, "Evento modificado correctamente");
				                dispose();

				            } else {

				                JOptionPane.showMessageDialog(null, "No se ha podido modificar el evento");

				            }

				        } catch (java.time.DateTimeException ex) {JOptionPane.showMessageDialog(VentanaModificarEvento.this, "La fecha seleccionada no es valida");
				        }
				    
					
				}
			});

	        setVisible(true);
	    }

}
