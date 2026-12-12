package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import jdbc.GestorBD;

public class EstadisticasVentas extends JFrame{
	
	private JLabel valorEntradas;
    private JLabel valorCompras;
    private JLabel valorEvento;
    private JLabel valorRecaudacion;
    private DefaultTableModel modelo;

    public EstadisticasVentas() {

        setTitle("GeTicket - Estadisticas de ventas");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color fondo = new Color(16, 24, 39);
        Color azul = new Color(29, 62, 93);
        Color verde = new Color(37, 74, 64);
        Color morado = new Color(63, 47, 91);

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(fondo);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        setContentPane(panelPrincipal);

        // CABECERA
        JPanel panelTitulo = new JPanel(new GridLayout(2, 1));
        panelTitulo.setBackground(fondo);

        JLabel titulo = new JLabel("ESTADISTICAS DE VENTAS");
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("GeTicket - Panel de administracion");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(160, 180, 205));

        panelTitulo.add(titulo);
        panelTitulo.add(subtitulo);

        panelPrincipal.add(panelTitulo, BorderLayout.NORTH);

        // PANEL CENTRAL
        JPanel panelCentral = new JPanel(new BorderLayout(15, 20));
        panelCentral.setBackground(fondo);

        panelPrincipal.add(panelCentral, BorderLayout.CENTER);

        // TARJETAS
        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        panelTarjetas.setBackground(fondo);
        panelTarjetas.setPreferredSize(new Dimension(0, 130));

        valorEntradas = new JLabel("0");
        valorCompras = new JLabel("0");
        valorEvento = new JLabel("Sin ventas");
        valorRecaudacion = new JLabel("0,00 €");

        panelTarjetas.add(crearTarjeta("ENTRADAS VENDIDAS", valorEntradas, azul));
        panelTarjetas.add(crearTarjeta("COMPRAS REALIZADAS", valorCompras, verde));
        panelTarjetas.add(crearTarjeta("EVENTO MAS VENDIDO", valorEvento, morado));  
        panelTarjetas.add(crearTarjeta("RECAUDACION TOTAL", valorRecaudacion, new Color(85, 65, 45)));

        panelCentral.add(panelTarjetas, BorderLayout.NORTH);

        // TABLA
        JPanel panelTabla = new JPanel(new BorderLayout(10, 10));
        panelTabla.setBackground(new Color(28, 41, 59));
        panelTabla.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel tituloTabla = new JLabel("RANKING DE EVENTOS");
        tituloTabla.setFont(new Font("Arial", Font.BOLD, 17));
        tituloTabla.setForeground(Color.WHITE);

        panelTabla.add(tituloTabla, BorderLayout.NORTH);

        String[] columnas = {
                "Posicion", "Evento",
                "Entradas vendidas", "Compras realizadas", "Ingresos (€)"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(35);
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        tabla.setShowGrid(false);
        tabla.setSelectionBackground(new Color(60, 110, 165));
        tabla.setSelectionForeground(Color.WHITE);

        tabla.getTableHeader().setBackground(new Color(36, 54, 75));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        tabla.getTableHeader().setPreferredSize(
                new Dimension(0, 35));

        // Colores alternos en las filas
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado, boolean foco, int fila, int columna) {

                super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);

                if (!seleccionado) {

                    if (fila % 2 == 0) {
                        setBackground(new Color(39, 54, 74));
                    } else {
                        setBackground(new Color(29, 43, 61));
                    }

                    setForeground(Color.WHITE);
                }

                if (columna == 0 || columna >= 2) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                return this;
            }
        };

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i)
                    .setCellRenderer(renderer);
        }

        tabla.getColumnModel().getColumn(0).setPreferredWidth(75);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(new Color(28, 41, 59));
        scroll.setBorder(null);

        panelTabla.add(scroll, BorderLayout.CENTER);
        panelCentral.add(panelTabla, BorderLayout.CENTER);

        // BOTONES INFERIORES
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.setBackground(fondo);

        JButton botonActualizar = new JButton("ACTUALIZAR");
        JButton botonCerrar = new JButton("CERRAR");

        botonActualizar.addActionListener(e -> cargarDatos());
        botonCerrar.addActionListener(e -> dispose());

        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrar);

        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        cargarDatos();

        setVisible(true);
    }

    // Crear una tarjeta con un titulo y un valor
    private JPanel crearTarjeta(
            String titulo, JLabel valor, Color color) {

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(color);
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 13));
        etiqueta.setForeground(new Color(200, 220, 240));

        valor.setFont(new Font("Arial", Font.BOLD, 22));
        valor.setForeground(Color.WHITE);

        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);

        return panel;
    }

    // Cargar las estadisticas reales desde SQLite
    private void cargarDatos() {

        ArrayList<Object[]> estadisticas = GestorBD.obtenerEstadisticasVentas();

        modelo.setRowCount(0);

        int totalEntradas = 0;
        int totalCompras = 0;
        double totalRecaudacion = 0;

        for (int i = 0; i < estadisticas.size(); i++) {

            Object[] datos = estadisticas.get(i);

            String evento = (String) datos[0];
            int entradas = (Integer) datos[1];
            int compras = (Integer) datos[2];
            double recaudacion = (Double) datos[3];

            totalEntradas += entradas;
            totalCompras += compras;
            totalRecaudacion += recaudacion;

            modelo.addRow(new Object[] {
                    i + 1,
                    evento,
                    entradas,
                    compras,
                    String.format("%.2f €", recaudacion)
            });
        }

        valorEntradas.setText("" + totalEntradas);
        valorCompras.setText("" + totalCompras);
        valorRecaudacion.setText(String.format("%.2f €", totalRecaudacion));

        if (estadisticas.size() > 0) {

            String mejorEvento =
                    (String) estadisticas.get(0)[0];

            valorEvento.setText(mejorEvento);

        } else {
            valorEvento.setText("Sin ventas");
        }
    }

}
