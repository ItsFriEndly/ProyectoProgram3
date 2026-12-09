package GUI;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import ClasesBase.Compra;
import ClasesBase.Usuario;
import jdbc.GestorBD;

public class MisCompras extends JFrame{
	
	 public MisCompras(Usuario usuario) {

	        setTitle("GeTicket - Mis compras");
	        setSize(850, 450);
	        setLocationRelativeTo(null);
	        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

	        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
	        setContentPane(panelPrincipal);

	        // Titulo
	        JLabel titulo = new JLabel("MIS COMPRAS");
	        titulo.setHorizontalAlignment(SwingConstants.CENTER);
	        titulo.setFont(new Font("Arial", Font.BOLD, 22));

	        panelPrincipal.add(titulo, BorderLayout.NORTH);

	        // Obtener las compras desde SQLite
	        ArrayList<Compra> compras = GestorBD.obtenerComprasUsuario(usuario.getId());

	        // Columnas de la tabla
	        String[] columnas = {
	                "Evento", "Fecha", "Recinto", "Tipo de entrada", "Cantidad"
	        };

	        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {

	            @Override
	            public boolean isCellEditable(int fila, int columna) {
	                return false;
	            }
	        };

	        // Rellenar la tabla
	        for (Compra compra : compras) {

	            Object[] fila = {
	                    compra.getNombreEvento(),
	                    compra.getFechaEvento(),
	                    compra.getRecinto(),
	                    compra.getTipoEntrada(),
	                    compra.getCantidad()
	            };

	            modelo.addRow(fila);
	        }

	        JTable tablaCompras = new JTable(modelo);
	        tablaCompras.setRowHeight(25);

	        JScrollPane scroll = new JScrollPane(tablaCompras);
	        panelPrincipal.add(scroll, BorderLayout.CENTER);

	        // Mensaje inferior
	        JLabel mensaje = new JLabel(
	                "Total de compras realizadas: " + compras.size()
	        );
	        mensaje.setHorizontalAlignment(SwingConstants.CENTER);

	        panelPrincipal.add(mensaje, BorderLayout.SOUTH);

	        setVisible(true);
	    }

}
