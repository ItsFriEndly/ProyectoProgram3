package jdbc;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import ClasesBase.Compra;
import ClasesBase.Evento;
import ClasesBase.TipoEntrada;
import ClasesBase.TipoEvento;
import ClasesBase.TipoUsuario;
import ClasesBase.Usuario;
import ClasesBase.Venue;
import Datos.DatosPrueba;

public class GestorBD {
	
	private static final String SQLITE_FILE = "resources/db/geticket.db";
    private static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;
    

    
    // Crear tabla venue
    public static void crearTablaVenue() {

        String sql = "CREATE TABLE IF NOT EXISTS Venue ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "aforo INTEGER NOT NULL"
                + ")";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabla Venue creada correctamente");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    
   
    // Crear tabla evento
    public static void crearTablaEvento() {

        String sql = "CREATE TABLE IF NOT EXISTS Evento ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "venue_id TEXT NOT NULL, "
                + "FOREIGN KEY (venue_id) REFERENCES Venue(id)"
                + ")";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabla Evento creada correctamente");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    
    // Crear tabla usuario
    public static void crearTablaUsuario() {

        String sql = "CREATE TABLE IF NOT EXISTS Usuario ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "contrasena TEXT NOT NULL, "
                + "tipo TEXT NOT NULL"
                + ")";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabla Usuario creada correctamente");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    
    
    
    // Insertamos recientos en la tabla
    public static void insertarVenue(Venue venue) {

        String sql = "INSERT INTO Venue (id, nombre, aforo) VALUES (?, ?, ?)";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, venue.getId());
            pstmt.setString(2, venue.getNombre());
            pstmt.setInt(3, venue.getAforo());
            pstmt.executeUpdate();
            System.out.println("Recinto insertado correctamente");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    
    
    // Insertamos eventos en la tabla
    public static boolean insertarEvento(Evento evento) {

        String sql = "INSERT INTO Evento (id, nombre, fecha, tipo, venue_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, evento.getId());
            pstmt.setString(2, evento.getNombre());
            pstmt.setString(3, evento.getFecha().toString());
            pstmt.setString(4, evento.getTipo().name());
            pstmt.setString(5, evento.getVenue().getId());
            pstmt.executeUpdate();
            System.out.println("Evento insertado correctamente");
            return true;

        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
    
    // Cargamos los recintos
    // Generados con IA
    public static void cargarVenuesPrueba() {
        Venue[] venues = {
            new Venue("V001", "Bilbao Arena", 10000),
            new Venue("V002", "San Mames", 53000),
            new Venue("V003", "BEC", 18000),
            new Venue("V004", "WiZink Center", 17000),
            new Venue("V005", "Anoeta", 39000),
            new Venue("V006", "Kursaal", 1800),
            new Venue("V007", "Mendizorrotza", 19000),
            new Venue("V008", "Palacio Euskalduna", 2100),
            new Venue("V009", "Buesa Arena", 15000),
            new Venue("V010", "Kobetamendi", 40000)
        };
        for (Venue venue : venues) {
            insertarVenue(venue);
        }
    }
    
    
    // Cargar eventos
    public static void cargarEventosPrueba() {
        ArrayList<Evento> eventos = DatosPrueba.cargarEventos();
        for (Evento evento : eventos) {
            insertarEvento(evento);
        }
    }
    
    
    
    // Obtener los eventos
    public static ArrayList<Evento> obtenerEventos() {

        ArrayList<Evento> eventos = new ArrayList<>();
        String sql = "SELECT e.id, e.nombre, e.fecha, e.tipo, "
                + "v.id AS venue_id, v.nombre AS venue_nombre, v.aforo "
                + "FROM Evento e "
                + "JOIN Venue v ON e.venue_id = v.id";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Venue venue = new Venue(
                        rs.getString("venue_id"),
                        rs.getString("venue_nombre"),
                        rs.getInt("aforo")
                );

                Evento evento = new Evento(
                        rs.getString("id"),
                        rs.getString("nombre"),
                        LocalDate.parse(rs.getString("fecha")),
                        TipoEvento.valueOf(rs.getString("tipo")),
                        venue
                );

                eventos.add(evento);
            }

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return eventos;
    }
    
    // Obtener recintos
    public static ArrayList<Venue> obtenerVenues() {
        ArrayList<Venue> venues = new ArrayList<Venue>();
        String sql = "SELECT * FROM Venue";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             while (rs.next()) {
            	 Venue venue = new Venue(
            			 rs.getString("id"),
            			 rs.getString("nombre"),
            			 rs.getInt("aforo")
                );
            	 venues.add(venue);
            }

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return venues;
    }
    
    
    // Eliminar eventos
    public static boolean eliminarEvento(String id) {

        String sql = "DELETE FROM Evento WHERE id = ?";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, id);
            int filas = pstmt.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
    
    
    // Modificar eventos
    public static boolean modificarEvento(Evento evento) {

        String sql = "UPDATE Evento SET nombre = ?, fecha = ?, tipo = ?, venue_id = ? WHERE id = ?";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, evento.getNombre());
            pstmt.setString(2, evento.getFecha().toString());
            pstmt.setString(3, evento.getTipo().name());
            pstmt.setString(4, evento.getVenue().getId());
            pstmt.setString(5, evento.getId());
            int filas = pstmt.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
    
    // Ayudado con IA
    // Guardar las contraseñas en SQLite
    public static String generarHash(char[] contrasena) {

        try {
            byte[] salt = new byte[16];

            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);

            PBEKeySpec spec = new PBEKeySpec(contrasena, salt, 120000, 256);

            SecretKeyFactory factory =SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            spec.clearPassword();

            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }
    
    
    // Ayudado con IA
    // Comprueba si la contraseña es la misma que la registrada
    public static boolean comprobarContrasena(char[] contrasena, String hashGuardado) {
        try {
            String[] partes = hashGuardado.split(":");
            if (partes.length != 2) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);
            PBEKeySpec spec = new PBEKeySpec(contrasena, salt, 120000, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashNuevo = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return MessageDigest.isEqual(hashOriginal, hashNuevo);

        } catch (GeneralSecurityException | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
    
    
    
    // Registrar Usuario
    public static boolean registrarUsuario(String nombre, String email, String hash) {

        String sql = "INSERT INTO Usuario (id, nombre, email, contrasena, tipo) "  + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, UUID.randomUUID().toString());
            pstmt.setString(2, nombre);
            pstmt.setString(3, email);
            pstmt.setString(4, hash);
            pstmt.setString(5, "COMPRADOR");
            int filas = pstmt.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
    
    
    // Iniciar Sesion
    public static Usuario iniciarSesion(String email, char[] contrasena) {

        String sql = "SELECT * FROM Usuario WHERE email = ?";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    String hashGuardado = rs.getString("contrasena");

                    if (comprobarContrasena(contrasena, hashGuardado)) {

                        Usuario usuario = new Usuario(
                                rs.getString("id"),
                                rs.getString("nombre"),
                                rs.getString("email"),
                                hashGuardado,
                                TipoUsuario.valueOf(rs.getString("tipo"))
                        );

                        return usuario;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return null;
    }
    
    
    
    public static void crearTablaCompra() {

        String sql = "CREATE TABLE IF NOT EXISTS Compra ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "usuario_id TEXT NOT NULL, "
                + "evento_id TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "tipo_entrada TEXT NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "FOREIGN KEY (usuario_id) REFERENCES Usuario(id), "
                + "FOREIGN KEY (evento_id) REFERENCES Evento(id)"
                + ")";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);

            System.out.println("Tabla Compra creada correctamente");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    
    
    public static boolean insertarCompra(String usuarioId, String eventoId,
            String nombre, String tipoEntrada, int cantidad) {

        String sql = "INSERT INTO Compra "
                + "(usuario_id, evento_id, nombre, tipo_entrada, cantidad) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, usuarioId);
            stmt.setString(2, eventoId);
            stmt.setString(3, nombre);
            stmt.setString(4, tipoEntrada);
            stmt.setInt(5, cantidad);

            int filas = stmt.executeUpdate();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al guardar la compra: " + e.getMessage());
            return false;
        }
    }
    
    
    
    // Guarda las compras de cada usuario
    public static ArrayList<Compra> obtenerComprasUsuario(String usuarioId) {

		ArrayList<Compra> compras = new ArrayList<Compra>();

		String sql = "SELECT Compra.id, Compra.usuario_id, Compra.evento_id, "
				+ "Compra.nombre, Compra.tipo_entrada, Compra.cantidad, "
				+ "Evento.nombre AS nombre_evento, Evento.fecha, "
				+ "Venue.nombre AS nombre_recinto "
				+ "FROM Compra "
				+ "JOIN Evento ON Compra.evento_id = Evento.id "
				+ "JOIN Venue ON Evento.venue_id = Venue.id "
				+ "WHERE Compra.usuario_id = ? "
				+ "ORDER BY Compra.id DESC";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement stmt = con.prepareStatement(sql)) {

			stmt.setString(1, usuarioId);

			try (ResultSet rs = stmt.executeQuery()) {

				while (rs.next()) {

					Compra compra = new Compra(
							rs.getInt("id"),
							rs.getString("usuario_id"),
							rs.getString("evento_id"),
							rs.getString("nombre_evento"),
							LocalDate.parse(rs.getString("fecha")),
							rs.getString("nombre_recinto"),
							rs.getString("nombre"),
							TipoEntrada.valueOf(rs.getString("tipo_entrada")),
							rs.getInt("cantidad")
					);

					compras.add(compra);
				}
			}

		} catch (SQLException e) {
			System.err.println("Error al obtener compras: " + e.getMessage());
		}

		return compras;
	}
    

    // Para guardar los datos estadisticos en el administrador
    public static ArrayList<Object[]> obtenerEstadisticasVentas() {

        ArrayList<Object[]> estadisticas = new ArrayList<Object[]>();

        String sql = "SELECT Evento.nombre, "
                + "SUM(Compra.cantidad) AS entradas, "
                + "COUNT(Compra.id) AS compras "
                + "FROM Compra "
                + "JOIN Evento ON Compra.evento_id = Evento.id "
                + "GROUP BY Evento.id, Evento.nombre "
                + "ORDER BY entradas DESC";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Object[] fila = {
                        rs.getString("nombre"),
                        rs.getInt("entradas"),
                        rs.getInt("compras")
                };

                estadisticas.add(fila);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener estadisticas: " + e.getMessage());
        }

        return estadisticas;
    }
    
    
    
    
    public static void main(String[] args) {
        crearTablaVenue();
        crearTablaEvento();
        crearTablaUsuario();
        crearTablaCompra();
  
    }
    
    


}
