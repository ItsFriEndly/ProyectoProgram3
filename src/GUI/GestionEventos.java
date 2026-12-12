package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import ClasesBase.Evento;
import jdbc.GestorBD;

public class GestionEventos extends JFrame{
	
	public GestionEventos() {
        setTitle("GeTicket - Gestión de eventos");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("GESTIÓN DE EVENTOS");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        add(titulo, BorderLayout.NORTH);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton botonAnadir = new JButton("AÑADIR");
        JButton botonModificar = new JButton("MODIFICAR");
        JButton botonEliminar = new JButton("ELIMINAR");
        JButton botonEstadisticas = new JButton("ESTADÍSTICAS");
        JButton botonCerrarSesion = new JButton("CERRAR SESION");

        panelBotones.add(botonAnadir);
        panelBotones.add(botonModificar);
        panelBotones.add(botonEliminar);
        panelBotones.add(botonEstadisticas);
        panelBotones.add(botonCerrarSesion);

        add(panelBotones, BorderLayout.SOUTH);
        
        
        // Cargar los eventos
        ArrayList<Evento> eventos = GestorBD.obtenerEventos();

        // Crear la tabla
        ModeloTablaEventos modelo = new ModeloTablaEventos(eventos, GestorBD.obtenerEntradasEventos());
        JTable tablaEventos = new JTable(modelo);
        
        // Renderer personalizado para mostrar las entradas disponibles
        DefaultTableCellRenderer rendererEntradas = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado, boolean foco, int fila, int columna) {

                super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
                int entradas = (Integer) valor;
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Arial", Font.BOLD, 13));

                if (entradas <= 0) {
                    setText("AGOTADO");
                    setBackground(new Color(160, 45, 45));
                    setForeground(Color.WHITE);

                } else if (entradas <= 10) {
                    setText(entradas + " - POCAS");
                    setBackground(new Color(230, 160, 50));
                    setForeground(Color.BLACK);

                } else {
                    setText(entradas + " disponibles");
                    setBackground(new Color(45, 125, 75));
                    setForeground(Color.WHITE);
                }

                // Respetar la selección de la fila
                if (seleccionado) {
                    setBackground(tabla.getSelectionBackground());
                    setForeground(tabla.getSelectionForeground());
                }

                return this;
            }
        };

        // Aplicar el renderer únicamente a la columna Entradas
        tablaEventos.getColumnModel().getColumn(5)
                .setCellRenderer(rendererEntradas);

        // Mejorar el aspecto de la tabla
        tablaEventos.setRowHeight(32);

        tablaEventos.getColumnModel().getColumn(5)
                .setPreferredWidth(145);
        
        
        // Boton estadisticas
        botonEstadisticas.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                new EstadisticasVentas();
            }
        });
        
        
        // Boton anadir
        botonAnadir.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaAnadirEvento(eventos, modelo);
			}
		});
        
        // Boton eliminar
        botonEliminar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				
				 int fila = tablaEventos.getSelectedRow();
			     if (fila == -1) {
			    	 
			         JOptionPane.showMessageDialog(null, "Selecciona un evento");
			         return;
			     }
			     int respuesta = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar este evento?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

			     if (respuesta == JOptionPane.YES_OPTION) {
			    	    Evento eventoSeleccionado = eventos.get(fila);
			    	    if (GestorBD.eliminarEvento(eventoSeleccionado.getId())) {
			    	        eventos.remove(fila);
			    	        modelo.fireTableDataChanged();
			    	        JOptionPane.showMessageDialog(null, "Evento eliminado correctamente");
			    	    } else {
			    	        JOptionPane.showMessageDialog(null, "No se ha podido eliminar el evento");
			    	    }
			    	}
			}
		});
        
        // Boton modificar
        botonModificar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
		        int fila = tablaEventos.getSelectedRow();
		        if (fila == -1) {
		            JOptionPane.showMessageDialog(null, "Selecciona un evento");
		            return;
		        }
		        Evento eventoSeleccionado = eventos.get(fila);
		        new VentanaModificarEvento(eventoSeleccionado, modelo, eventos);
		    
				
			}
		});
        

        botonCerrarSesion.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();
                new Login();

            }
        });

        // Añadir la barra de desplazamiento
        JScrollPane scroll = new JScrollPane(tablaEventos);
        add(scroll, BorderLayout.CENTER);

        setVisible(true);
	}

}
