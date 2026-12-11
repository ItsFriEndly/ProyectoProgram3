package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.ScrollPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import ClasesBase.Evento;
import ClasesBase.TipoEntrada;
import ClasesBase.Usuario;
import ClasesBase.Venue;
import Datos.DatosPrueba;
import jdbc.GestorBD;

public class GUI {
	
	public static void main(String[] args) {
		
		new Login();
	}
	
	public static void inicializar(Usuario usuario) {
		
		// Ventana
		JFrame frame = new JFrame();
		frame.setTitle("GeTicket");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setBounds(300, 150, 900, 600);
		JPanel mainContentPanel = new JPanel();
		mainContentPanel.setLayout(new BorderLayout());
		mainContentPanel.setOpaque(true);
		frame.add(mainContentPanel);
		
		// Barra Lateral Izquierda
		JPanel toolPanel = new JPanel();
		toolPanel.setLayout(new GridBagLayout());
		toolPanel.setBackground(new Color(24, 43, 73));
		toolPanel.setOpaque(true);
		toolPanel.setBorder(BorderFactory.createLineBorder(new Color(53, 79, 114), 3));
		toolPanel.setPreferredSize(new Dimension(150, 0));
		mainContentPanel.add(toolPanel, BorderLayout.WEST);
		
		JButton botonEventos = new JButton("Eventos");
		botonEventos.setBackground(Color.WHITE);
		botonEventos.setForeground(Color.BLACK);
		JButton botonCuenta = new JButton("Compras");
		botonCuenta.addActionListener(new ActionListener() {

		    @Override
		    public void actionPerformed(ActionEvent e) {
		        new MisCompras(usuario);
		    }
		});
		botonCuenta.setBackground(Color.WHITE);
		botonCuenta.setForeground(Color.BLACK);
		JButton botonCerrarSesion = new JButton("Cerrar sesión");
		botonCerrarSesion.addActionListener(new ActionListener() {

		    @Override
		    public void actionPerformed(ActionEvent e) {

		        frame.dispose();
		        new Login();

		    }
		});
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.insets = new Insets(20, 20, 20, 20);
		toolPanel.add(botonEventos, gbc);
		toolPanel.add(botonCuenta, gbc);
		toolPanel.add(botonCerrarSesion, gbc);
		
		// Panel Centro
		JPanel centerPanel = new JPanel(new BorderLayout());
		centerPanel.setBackground(Color.LIGHT_GRAY);
		mainContentPanel.add(centerPanel, BorderLayout.CENTER);
		
		// Table de Eventos
		JLabel tituloEventos = new JLabel("EVENTOS DISPONIBLES");
		tituloEventos.setHorizontalAlignment(SwingConstants.CENTER);
		centerPanel.add(tituloEventos, BorderLayout.NORTH);
		ArrayList<Evento> listaEventos = GestorBD.obtenerEventos();
		ModeloTablaEventos modeloTabla = new ModeloTablaEventos(listaEventos, DatosPrueba.cargarEntradas());
		JTable tablaEventos = new JTable(modeloTabla);
		tablaEventos.getColumnModel().getColumn(0).setPreferredWidth(45);
		tablaEventos.getColumnModel().getColumn(1).setPreferredWidth(180);
		tablaEventos.getColumnModel().getColumn(2).setPreferredWidth(90);
		tablaEventos.getColumnModel().getColumn(3).setPreferredWidth(90);
		tablaEventos.getColumnModel().getColumn(4).setPreferredWidth(150);
		tablaEventos.getColumnModel().getColumn(5).setPreferredWidth(25);

		tablaEventos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		JScrollPane scrollTabla = new JScrollPane(tablaEventos);
		centerPanel.add(scrollTabla, BorderLayout.CENTER);
		
		
		// Panel inferior con boton Comprar
		JPanel panelBotones = new JPanel();
		JButton botonComprar = new JButton("COMPRAR ENTRADAS");
		panelBotones.add(botonComprar);

		mainContentPanel.add(panelBotones, BorderLayout.SOUTH);
		
		botonComprar.addActionListener(new ActionListener() {

		    @Override
		    public void actionPerformed(ActionEvent e) {

		        int fila = tablaEventos.getSelectedRow();
		        if (fila == -1) {
		            JOptionPane.showMessageDialog(frame, "Selecciona un evento primero");
		            return;
		        }
		        int filaModelo = tablaEventos.convertRowIndexToModel(fila);
		        Evento eventoSeleccionado = listaEventos.get(filaModelo);
		        new VentanaCompra(eventoSeleccionado, usuario, modeloTabla);
		    }
		});
		
		tablaEventos.addMouseListener(new MouseListener() {
			
			@Override
			public void mouseReleased(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseEntered(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseClicked(MouseEvent e) {
				
				int fila = tablaEventos.getSelectedRow();
		        if (fila != -1) {
		        	int filaModelo = tablaEventos.convertRowIndexToModel(fila);
		        	Evento eventoSeleccionado = listaEventos.get(filaModelo);
		        	System.out.println("Evento seleccionado: " + eventoSeleccionado.getNombre());
		        }
				
			}
		});
		
		
		frame.setVisible(true);
		
	}
}
