package BD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ClasesBase.Evento;
import ClasesBase.TipoEvento;
import ClasesBase.Venue;

public class GestorBD {
	
	private final String BD_URL = "resources/bd/GeTicket.db";
	
	public void insertarEvento(Evento evento) {
		String sql = "INSERT INTO Evento (id, nombre, fecha, id_tipo, id_venue) VALUES (?, ?, ?, ?, ?)";
		 try (Connection conn = DriverManager.getConnection(BD_URL);
				 PreparedStatement pstmt = conn.prepareStatement(sql)) {
					 pstmt.setString(1, evento.getId());
					 pstmt.setString(2, evento.getNombre());
					 pstmt.setString(3, evento.getFecha().toString());
					 switch (evento.getTipo()) {
					 	case TipoEvento.FESTIVAL: {
					 		pstmt.setInt(4, 1);
					 		break;
					 	}
					 	case TipoEvento.FERIA: {
					 		pstmt.setInt(4, 2);
					 		break;
					 	}
					 	case TipoEvento.CONCIERTO: {
					 		pstmt.setInt(4, 3);
					 		break;
					 	}
					 	case TipoEvento.DEPORTIVO: {
					 		pstmt.setInt(4, 4);
					 		break;
					 	}
					 default:
						throw new IllegalArgumentException("Unexpected value: " + evento.getTipo());
					}
					 pstmt.setString(5, evento.getVenue().getId());
					 pstmt.executeUpdate();
				 } catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	}
	
	public void borrarEvento(Evento evento) {
		String sql = "DELETE FROM Evento WHERE id = ?";
		 try (Connection conn = DriverManager.getConnection(BD_URL);
				 PreparedStatement pstmt = conn.prepareStatement(sql)) {
					 pstmt.setString(1, evento.getId());
					 pstmt.executeUpdate();
				 } catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	}
	
	public List<Evento> getEventos() {
		String sql = "SELECT * FROM Evento";
		List<Evento> eventos = new ArrayList<Evento>();
		 try (Connection conn = DriverManager.getConnection(BD_URL);
				 PreparedStatement pstmt = conn.prepareStatement(sql)) {
					 try (ResultSet rs = pstmt.executeQuery()) {
						 while (rs.next()) {
							 TipoEvento tipo;
							 switch (rs.getInt("id_tipo")) {
							 	case 1: {
							 		tipo = TipoEvento.FESTIVAL;
							 		break;
							 	}
							 	case 2: {
							 		tipo = TipoEvento.FERIA;
							 		break;
							 	}
							 	case 3: {
							 		tipo = TipoEvento.CONCIERTO;
							 		break;
							 	}
							 	case 4: {
							 		tipo = TipoEvento.DEPORTIVO;
							 		break;
							 	}
							default:
								throw new IllegalArgumentException("Unexpected value: " + rs.getInt("id_tipo"));
							}
							 Evento nuevo = new Evento(rs.getString("id"),rs.getString("nombre"),
									 LocalDate.parse(rs.getString("fecha")), tipo, getVenue(rs.getString("id_venue")));
							 eventos.add(nuevo);
						 }
					 }
					 
				 } catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
		 return eventos;
	}
	
	public Venue getVenue(String id) {
		String sql = "SELECT * FROM Venue WHERE id = ?";
		Venue venue = null;
		 try (Connection conn = DriverManager.getConnection(BD_URL);
				 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			 		pstmt.setString(1, id);
			 		try (ResultSet rs = pstmt.executeQuery()) {
			 			if (rs.next()) {
			 				venue = new Venue(id, rs.getString("nombre"), rs.getInt("aforo"));
			 			}
			 		} catch (SQLException e1) {
			 			// TODO Auto-generated catch block
						e1.printStackTrace();
			 		}
		 } catch (SQLException e2) {
		 			// TODO Auto-generated catch block
		 			e2.printStackTrace();
		 }
		return venue;
	}
}
