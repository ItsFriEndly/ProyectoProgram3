package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;


import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import ClasesBase.Evento;
import ClasesBase.TipoEntrada;
import ClasesBase.Usuario;
import jdbc.GestorBD;

public class VentanaCompra extends JFrame {
	
	 public VentanaCompra(Evento evento, Usuario usuario, ModeloTablaEventos modelo) {

	        setTitle("GeTicket - Comprar entradas");
	        setSize(600, 550);
	        setLocationRelativeTo(null);
	        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

	        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
	        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
	        setContentPane(panelPrincipal);

	        // Titulo
	        JLabel titulo = new JLabel("COMPRAR ENTRADAS");
	        titulo.setHorizontalAlignment(SwingConstants.CENTER);
	        titulo.setFont(new Font("Arial", Font.BOLD, 22));

	        panelPrincipal.add(titulo, BorderLayout.NORTH);

	        // Panel central con informacion y formulario
	        JPanel panelCentral = new JPanel(new GridLayout(2, 1, 10, 15));
	        panelPrincipal.add(panelCentral, BorderLayout.CENTER);

	        // INFORMACION DEL EVENTO
	        JPanel panelInfo = new JPanel(new GridLayout(4, 2, 10, 10));
	        panelInfo.setBorder(BorderFactory.createTitledBorder("INFORMACION DEL EVENTO"));

	        panelInfo.add(new JLabel("Nombre:"));
	        panelInfo.add(new JLabel(evento.getNombre()));

	        panelInfo.add(new JLabel("Fecha:"));
	        panelInfo.add(new JLabel(evento.getFecha().toString()));

	        panelInfo.add(new JLabel("Tipo:"));
	        panelInfo.add(new JLabel(evento.getTipo().toString()));

	        panelInfo.add(new JLabel("Recinto:"));
	        panelInfo.add(new JLabel(evento.getVenue().getNombre()));

	        JPanel contenedorInfo = new JPanel(new GridBagLayout());
	        panelInfo.setPreferredSize(new Dimension(490, 180));
	        contenedorInfo.add(panelInfo);

	        panelCentral.add(contenedorInfo);

	        // DATOS DE LA COMPRA
	        JPanel panelDatos = new JPanel(new GridLayout(3, 2, 10, 15));
	        panelDatos.setBorder(BorderFactory.createTitledBorder("DATOS DE LA COMPRA"));
	        panelDatos.setPreferredSize(new Dimension(490, 165));

	        // Nombre del comprador
	        panelDatos.add(new JLabel("Nombre del comprador:"));

	        JTextField campoNombre = new JTextField();
	        panelDatos.add(campoNombre);

	        // Tipo de entrada
	        panelDatos.add(new JLabel("Tipo de entrada:"));

	        JComboBox<TipoEntrada> comboTipo =
	                new JComboBox<TipoEntrada>(TipoEntrada.values());

	        panelDatos.add(comboTipo);

	        // Cantidad
	        panelDatos.add(new JLabel("Cantidad de entradas:"));

	        JComboBox<Integer> comboCantidad = new JComboBox<Integer>();

	        for (int i = 1; i <= 10; i++) {
	            comboCantidad.addItem(i);
	        }

	        panelDatos.add(comboCantidad);

	        JPanel contenedorDatos = new JPanel(new GridBagLayout());
	        contenedorDatos.add(panelDatos);

	        panelCentral.add(contenedorDatos);

	        // BOTONES
	        JPanel panelBotones = new JPanel(new FlowLayout());

	        JButton botonConfirmar = new JButton("CONFIRMAR COMPRA");
	        JButton botonCancelar = new JButton("CANCELAR");

	        panelBotones.add(botonConfirmar);
	        panelBotones.add(botonCancelar);

	        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

	        // Cancelar compra
	        botonCancelar.addActionListener(new ActionListener() {

	            @Override
	            public void actionPerformed(ActionEvent e) {
	                dispose();
	            }
	        });

	        // Confirmar compra
	        botonConfirmar.addActionListener(new ActionListener() {

	            @Override
	            public void actionPerformed(ActionEvent e) {

	                String nombre = campoNombre.getText().trim();
	                TipoEntrada tipo = (TipoEntrada) comboTipo.getSelectedItem();
	                int cantidad = (Integer) comboCantidad.getSelectedItem();
	                int entradasActuales = modelo.getEntradas(evento.getId());

	                // Comprobar el nombre
	                if (nombre.isEmpty()) {
	                    JOptionPane.showMessageDialog(
	                            VentanaCompra.this,
	                            "Introduce el nombre del comprador");
	                    return;
	                }
	                
	                // Comprobar que hay entradas suficientes
	                if (cantidad > entradasActuales) {
	                    JOptionPane.showMessageDialog(
	                            VentanaCompra.this,
	                            "No hay suficientes entradas disponibles (quedan " + entradasActuales + ")");
	                    return;
	                }

	                // Desactivar botones mientras se procesa
	                botonConfirmar.setEnabled(false);
	                botonCancelar.setEnabled(false);

	                // Crear barra de progreso
	                JProgressBar barraProgreso = new JProgressBar(0, 100);
	                barraProgreso.setStringPainted(true);
	                JButton botonCancelarDialogo = new JButton("Cancelar");

	                Object[] contenido = {
	                        "Procesando compra...",
	                        barraProgreso,
	                        botonCancelarDialogo
	                };

	                JOptionPane optionPane = new JOptionPane(
	                        contenido,
	                        JOptionPane.INFORMATION_MESSAGE,
	                        JOptionPane.DEFAULT_OPTION,
	                        null,
	                        new Object[]{},
	                        null
	                );

	                JDialog dialogoCarga =
	                        optionPane.createDialog(VentanaCompra.this, "Procesando compra");

	                dialogoCarga.setDefaultCloseOperation(
	                        JDialog.DO_NOTHING_ON_CLOSE);

	                // Hilo para simular el procesamiento de la compra
	                Thread hilo = new Thread(new Runnable() {

						@Override
						public void run() {
							try {
								for (int i = 0; i <= 100; i += 5) {
									Thread.sleep(100);
									final int progreso = i;
									SwingUtilities.invokeLater(new Runnable() {

										@Override
										public void run() {
											barraProgreso.setValue(progreso);
										}
									});
								}

								// Guardar compra en SQLite
								boolean guardada = GestorBD.insertarCompra(
										usuario.getId(),
										evento.getId(),
										nombre,
										tipo.toString(),
										cantidad
								);
								

								SwingUtilities.invokeLater(new Runnable() {

									@Override
									public void run() {

										dialogoCarga.dispose();

										if (guardada) {
											// Restar el numero de entradas compradas al disponible del modelo de tabla
											int nuevasEntradas = modelo.getEntradas(evento.getId()) - cantidad;
										    modelo.actualizarEntradas(evento.getId(), nuevasEntradas);

											JOptionPane.showMessageDialog(
													VentanaCompra.this,
													"Compra realizada correctamente\n"
													+ "Evento: " + evento.getNombre() + "\n"
													+ "Nombre: " + nombre + "\n"
													+ "Tipo de entrada: " + tipo + "\n"
													+ "Cantidad: " + cantidad
											);

											dispose();

										} else {

											JOptionPane.showMessageDialog(
													VentanaCompra.this,
													"No se ha podido guardar la compra"
											);

											botonConfirmar.setEnabled(true);
											botonCancelar.setEnabled(true);
										}
									}
								});

							} catch (InterruptedException ex) {

								Thread.currentThread().interrupt();

								SwingUtilities.invokeLater(new Runnable() {

									@Override
									public void run() {

										dialogoCarga.dispose();
										botonConfirmar.setEnabled(true);
										botonCancelar.setEnabled(true);
									}
								});
							}
						}
					});
	                
	                botonCancelarDialogo.addActionListener(new ActionListener() {
						
						@Override
						public void actionPerformed(ActionEvent e) {
							
							hilo.interrupt();
							dialogoCarga.dispose();
							
						}
					});

	                hilo.start();
	                dialogoCarga.setVisible(true);
	            }
	        });

	        setVisible(true);
	    }

}
