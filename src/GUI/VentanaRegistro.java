package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import jdbc.GestorBD;

public class VentanaRegistro extends JFrame{
	
	public VentanaRegistro() {

        setTitle("GeTicket - Registrarse");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("REGISTRARSE");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        add(titulo, BorderLayout.NORTH);
        
        // Panel con los datos del registro
        JPanel panelDatos = new JPanel(new GridLayout(4, 2, 10, 10));
        panelDatos.setPreferredSize(new Dimension(400, 160));

        // Nombre
        panelDatos.add(new JLabel("Nombre:"));
        JTextField campoNombre = new JTextField();
        panelDatos.add(campoNombre);

        // Correo
        panelDatos.add(new JLabel("Correo:"));
        JTextField campoCorreo = new JTextField();
        panelDatos.add(campoCorreo);

        // Contraseña
        panelDatos.add(new JLabel("Contraseña:"));
        JPasswordField campoContrasena = new JPasswordField();
        panelDatos.add(campoContrasena);

        // Confirmar contraseña
        panelDatos.add(new JLabel("Repetir contraseña:"));
        JPasswordField campoConfirmar = new JPasswordField();
        panelDatos.add(campoConfirmar);

        // Centrar el formulario
        JPanel panelContenedor = new JPanel(new GridBagLayout());
        panelContenedor.add(panelDatos);

        add(panelContenedor, BorderLayout.CENTER);
        
     // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton botonCrearCuenta = new JButton("CREAR CUENTA");
        panelBotones.add(botonCrearCuenta);
        botonCrearCuenta.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				String nombre = campoNombre.getText().trim();
		        String correo = campoCorreo.getText().trim();
		        char[] contrasena = campoContrasena.getPassword();
		        char[] confirmar = campoConfirmar.getPassword();

		        // Comprobar campos vacíos
		        if (nombre.isEmpty() || correo.isEmpty()
		                || contrasena.length == 0 || confirmar.length == 0) {

		            JOptionPane.showMessageDialog(null, "Rellena todos los campos");
		            return;
		        }

		        // Comprobar el correo
		        if (!correo.contains("@") || !correo.contains(".")) {
		            JOptionPane.showMessageDialog(null, "Introduce un correo válido");
		            return;
		        }

		        // Comprobar contraseña
		        if (contrasena.length < 8) {
		            JOptionPane.showMessageDialog(null, "La contraseña debe tener al menos 8 caracteres");
		            return;
		        }

		        // Comprobar que coinciden
		        if (!Arrays.equals(contrasena, confirmar)) {
		            JOptionPane.showMessageDialog(null, "Las contraseñas no coinciden");
		            return;
		        }

		     // Generar el hash de la contraseña
		        String hash = GestorBD.generarHash(contrasena);

		        // Borrar las contraseñas de los arrays
		        Arrays.fill(contrasena, '\0');
		        Arrays.fill(confirmar, '\0');

		        // Comprobar si se ha generado correctamente
		        if (hash == null) {
		            JOptionPane.showMessageDialog(null, "Error al procesar la contraseña");
		            return;
		        }

		        // Guardar el comprador en SQLite
		        if (GestorBD.registrarUsuario(nombre, correo, hash)) {

		            JOptionPane.showMessageDialog(null, "Cuenta creada correctamente");
		            dispose();

		        } else {

		            JOptionPane.showMessageDialog(null,
		                    "No se ha podido crear la cuenta. Comprueba si el correo ya está registrado");
		        }
				
			}
		});

        add(panelBotones, BorderLayout.SOUTH);

        setVisible(true);
    }

}
