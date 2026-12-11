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
	        JPanel panelDatos = new JPanel(new GridLayout(5, 2, 10, 10));
	        panelDatos.setPreferredSize(new Dimension(400, 190));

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
	        panelDatos.add(new JLabel("Fecha (AAAA-MM-DD):"));
	        JTextField campoFecha = new JTextField(evento.getFecha().toString());
	        panelDatos.add(campoFecha);
	        
	        // Entradas
	        panelDatos.add(new JLabel("Numero de entradas:"));
	        JSpinner spinnerEntradas = new JSpinner(new SpinnerNumberModel(modelo.getEntradas(evento.getId()), 0, 100000, 10));
			panelDatos.add(spinnerEntradas);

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
				        String fecha = campoFecha.getText().trim();
				        int entradas = (Integer) spinnerEntradas.getValue();
				        TipoEvento tipo = (TipoEvento) comboTipo.getSelectedItem();
				        String nombreRecinto = (String) comboRecinto.getSelectedItem();

				        // Comprobar campos vacíos
				        if (nombre.isEmpty() || fecha.isEmpty()) {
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
				            LocalDate fechaNueva = LocalDate.parse(fecha);

				         // Crear un evento con los datos modificados
				            Evento eventoModificado = new Evento(
				                    evento.getId(),
				                    nombre,
				                    fechaNueva,
				                    tipo,
				                    recinto
				            );

				            // Guardar los cambios en SQLite
				            if (GestorBD.modificarEvento(eventoModificado)) {

				                // Actualizar el evento de la tabla
				                evento.setNombre(nombre);
				                evento.setFecha(fechaNueva);
				                evento.setTipo(tipo);
				                evento.setVenue(recinto);
				                modelo.fireTableDataChanged();
				                modelo.actualizarEntradas(evento.getId(), entradas);
				                JOptionPane.showMessageDialog(null, "Evento modificado correctamente");
				                dispose();

				            } else {

				                JOptionPane.showMessageDialog(null, "No se ha podido modificar el evento");

				            }

				        } catch (DateTimeParseException ex) {
				            JOptionPane.showMessageDialog(null, "La fecha debe tener el formato AAAA-MM-DD");
				        }
				    
					
				}
			});

	        setVisible(true);
	    }

}
