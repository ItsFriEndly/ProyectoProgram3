package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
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

public class VentanaAnadirEvento extends JFrame{
		public VentanaAnadirEvento(ArrayList<Evento> eventos, ModeloTablaEventos modelo) {

			setTitle("GeTicket - Añadir evento");
			setSize(500, 400);
			setLocationRelativeTo(null);
			setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

			setLayout(new BorderLayout());

			JLabel titulo = new JLabel("AÑADIR EVENTO");
			titulo.setHorizontalAlignment(SwingConstants.CENTER);

			add(titulo, BorderLayout.NORTH);
			
			// Panel con los datos del evento
			JPanel panelDatos = new JPanel(new GridLayout(0, 2, 10, 10));
			panelDatos.setPreferredSize(new Dimension(400, 300));

			// ID
			panelDatos.add(new JLabel("ID: "));
			JTextField campoId = new JTextField("E");
			panelDatos.add(campoId);

			// Nombre
			panelDatos.add(new JLabel("Nombre:"));
			JTextField campoNombre = new JTextField();
			panelDatos.add(campoNombre);

			// Fecha
			panelDatos.add(new JLabel("Fecha del evento:"));
			JPanel panelFecha = new JPanel(new GridLayout(1, 3, 5, 0));
			JSpinner spinnerDia = new JSpinner(new SpinnerNumberModel(1, 1, 31, 1));
			JSpinner spinnerMes = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
			JSpinner spinnerAnio = new JSpinner(new SpinnerNumberModel(2027, 2026, 2100, 1));
			panelFecha.add(spinnerDia);
			panelFecha.add(spinnerMes);
			panelFecha.add(spinnerAnio);

			panelDatos.add(panelFecha);
			
			// Entradas
			panelDatos.add(new JLabel("Numero de entradas:"));
			JSpinner spinnerEntradas = new JSpinner(new SpinnerNumberModel(100, 0, 100000, 10));
			panelDatos.add(spinnerEntradas);
			
			// Precios de las entradas
			panelDatos.add(new JLabel("Precio NORMAL (€):"));
			JSpinner spinnerNormal = new JSpinner(new SpinnerNumberModel(30.0, 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerNormal);

			panelDatos.add(new JLabel("Precio PREMIUM (€):"));
			JSpinner spinnerPremium = new JSpinner(new SpinnerNumberModel(50.0, 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerPremium);

			panelDatos.add(new JLabel("Precio VIP (€):"));
			JSpinner spinnerVip = new JSpinner(new SpinnerNumberModel(100.0, 0.0, 10000.0, 1.0));
			panelDatos.add(spinnerVip);

			// Tipo de evento
			panelDatos.add(new JLabel("Tipo:"));
			JComboBox<TipoEvento> comboTipo = new JComboBox<>(TipoEvento.values());
			panelDatos.add(comboTipo);
			
			// Recinto
			panelDatos.add(new JLabel("Recinto:"));
			ArrayList<Venue> venues = GestorBD.obtenerVenues();
			JComboBox<String> comboRecinto = new JComboBox<>();
			for (Venue venue : venues) {
			    comboRecinto.addItem(venue.getNombre());
			}
			panelDatos.add(comboRecinto);
			JPanel panelContenedor = new JPanel(new GridBagLayout());
			panelContenedor.add(panelDatos);
			add(panelContenedor, BorderLayout.CENTER);
			
			// Panel de botones
			JPanel panelBotones = new JPanel(new FlowLayout());
			JButton botonGuardar = new JButton("GUARDAR EVENTO");
			panelBotones.add(botonGuardar);
			add(panelBotones, BorderLayout.SOUTH);
			
			botonGuardar.addActionListener(new ActionListener() {
			    @Override
			    public void actionPerformed(ActionEvent e) {
			        String id = campoId.getText();
			        String nombre = campoNombre.getText();
			        int dia = (Integer) spinnerDia.getValue();
			        int mes = (Integer) spinnerMes.getValue();
			        int anio = (Integer) spinnerAnio.getValue();
			        int entradas = (Integer) spinnerEntradas.getValue();
			        double precioNormal = ((Number) spinnerNormal.getValue()).doubleValue();
			        double precioPremium = ((Number) spinnerPremium.getValue()).doubleValue();
			        double precioVip = ((Number) spinnerVip.getValue()).doubleValue();
			        TipoEvento tipo = (TipoEvento) comboTipo.getSelectedItem();
			        
			        // Comprobar que los campos no estén vacíos
			        if (id.isBlank() || nombre.isBlank()) {
			            JOptionPane.showMessageDialog(null, "Rellena todos los campos");
			            return;
			        }
			        

			        // Comprobar que el ID no esté repetido
			        for (Evento ev : eventos) {
			            if (ev.getId().equals(id)) {
			                JOptionPane.showMessageDialog(null, "Ya existe un evento con ese ID");
			                return;
			            }
			        }

			        // Buscar el recinto seleccionado
			        String nombreRecinto = (String) comboRecinto.getSelectedItem();
			        Venue recinto = null;

			        for (Venue venue : venues) {
			            if (venue.getNombre().equals(nombreRecinto)) {
			                recinto = venue;
			                break;
			            }
			        }

			        if (recinto == null) {
			            JOptionPane.showMessageDialog(null, "No se ha encontrado el recinto");
			            return;
			        }

			        // Crear y guardar el evento
			        try {
			        	LocalDate fechaEvento = LocalDate.of(anio, mes, dia);
			            Evento nuevoEvento = new Evento(id, nombre, fechaEvento, tipo, recinto);
			            if (GestorBD.insertarEvento(nuevoEvento, entradas, precioNormal, precioPremium, precioVip)) {
			                modelo.anadirEvento(nuevoEvento, entradas);
			                JOptionPane.showMessageDialog(VentanaAnadirEvento.this, "Evento añadido correctamente");
			                dispose();
			            } else {
			                JOptionPane.showMessageDialog(VentanaAnadirEvento.this, "No se ha podido guardar el evento");
			            }

			        } catch (java.time.DateTimeException ex) {
			            JOptionPane.showMessageDialog(VentanaAnadirEvento.this, "La fecha seleccionada no es valida");
			        }

			    }
			});

			setVisible(true);
    }


}
