package jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

import ClasesBase.Evento;
import ClasesBase.TipoEvento;
import ClasesBase.Venue;
import Datos.DatosPrueba;

public class GestorBD {
	
	private static final String SQLITE_FILE = "resources/db/geticket.db";
    private static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;
    

    
    // Tabla venue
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
    
    
   
    // Tabla evento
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
    // Generado con IA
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
    
    
    
    public static void main(String[] args) {
        crearTablaVenue();
        crearTablaEvento();
    }
    
    


}
