package Arrays;
/**
 *
 * @author ROGGER
 */
import MODELO.HorarioDTO;
import DataBase.DatabaseConnection;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HorariosArray {

    // Generar código automático H001, H002, ...
    public String generarCodigo() {
        String sql = "SELECT codigo FROM horarios WHERE codigo LIKE 'H%' ORDER BY codigo DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo");
                int num = Integer.parseInt(ultimoCodigo.substring(1)) + 1;
                return String.format("H%03d", num);
            } else {
                return "H001";
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar código: " + e.getMessage());
            return "H001";
        }
    }

    // Agregar horario
    public boolean agregarHorario(HorarioDTO h) {
        // Validar que el doctor exista
        if (!existeDoctor(h.getDoctor())) {
            JOptionPane.showMessageDialog(null, "El doctor especificado no existe.");
            return false;
        }

        String sql = "INSERT INTO horarios (codigo, doctor_codigo, dia, hora_inicio, hora_fin) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Obtener código del doctor por nombre completo
            String codigoDoctor = obtenerCodigoDoctor(h.getDoctor());
            if (codigoDoctor == null) {
                JOptionPane.showMessageDialog(null, "No se pudo encontrar el código del doctor.");
                return false;
            }
            
            stmt.setString(1, h.getCodigo());
            stmt.setString(2, codigoDoctor);
            stmt.setDate(3, new java.sql.Date(h.getDia().getTime()));
            stmt.setTime(4, java.sql.Time.valueOf(h.getHoraInicio() + "00:00"));
            stmt.setTime(5, java.sql.Time.valueOf(h.getHoraFin() + "00:00"));
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Horario agregado correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                if (e.getMessage().contains("unique_doctor_dia_hora")) {
                    JOptionPane.showMessageDialog(null, "El doctor ya tiene un horario registrado para esa fecha y hora de inicio.");
                } else {
                    JOptionPane.showMessageDialog(null, "El código de horario ya existe.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar horario: " + e.getMessage());
            }
        }
        return false;
    }

    // Verificar si existe doctor
    private boolean existeDoctor(String nombreCompleto) {
        String sql = "SELECT COUNT(*) FROM doctores WHERE CONCAT(nombre, ' ', apellidos) = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreCompleto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar doctor: " + e.getMessage());
        }
        
        return false;
    }

    // Obtener código del doctor por nombre completo
    private String obtenerCodigoDoctor(String nombreCompleto) {
        String sql = "SELECT codigo FROM doctores WHERE CONCAT(nombre, ' ', apellidos) = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreCompleto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("codigo");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener código del doctor: " + e.getMessage());
        }
        
        return null;
    }

    // Actualizar horario
    public boolean actualizarHorario(HorarioDTO hActualizado) {
        String sql = "UPDATE horarios SET doctor_codigo=?, dia=?, hora_inicio=?, hora_fin=? WHERE codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String codigoDoctor = obtenerCodigoDoctor(hActualizado.getDoctor());
            if (codigoDoctor == null) {
                JOptionPane.showMessageDialog(null, "No se pudo encontrar el código del doctor.");
                return false;
            }
            
            stmt.setString(1, codigoDoctor);
            stmt.setDate(2, new java.sql.Date(hActualizado.getDia().getTime()));
            stmt.setTime(3, java.sql.Time.valueOf(hActualizado.getHoraInicio() + ":00"));
            stmt.setTime(4, java.sql.Time.valueOf(hActualizado.getHoraFin() + ":00"));
            stmt.setString(5, hActualizado.getCodigo());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Horario actualizado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Horario no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "El doctor ya tiene un horario para esa fecha y hora.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al actualizar horario: " + e.getMessage());
            }
            return false;
        }
    }

    // Eliminar horario
    public boolean eliminarHorario(String codigo) {
        String sql = "DELETE FROM horarios WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Horario eliminado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Horario no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar horario: " + e.getMessage());
            return false;
        }
    }

    // Obtener lista de horarios
    public List<HorarioDTO> getListaHorarios() {
        List<HorarioDTO> lista = new ArrayList<>();
        String sql = "SELECT h.codigo, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "h.dia, h.hora_inicio, h.hora_fin " +
                     "FROM horarios h " +
                     "JOIN doctores d ON h.doctor_codigo = d.codigo " +
                     "ORDER BY h.dia, h.hora_inicio";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String horaInicio = rs.getTime("hora_inicio").toString().substring(0, 5); // HH:mm
                String horaFin = rs.getTime("hora_fin").toString().substring(0, 5); // HH:mm
                
                HorarioDTO h = new HorarioDTO(
                    rs.getString("codigo"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("dia"),
                    horaInicio,
                    horaFin
                );
                lista.add(h);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener horarios: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar horarios por doctor
    public List<HorarioDTO> buscarPorDoctor(String nombreDoctor) {
        List<HorarioDTO> lista = new ArrayList<>();
        String sql = "SELECT h.codigo, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "h.dia, h.hora_inicio, h.hora_fin " +
                     "FROM horarios h " +
                     "JOIN doctores d ON h.doctor_codigo = d.codigo " +
                     "WHERE CONCAT(d.nombre, ' ', d.apellidos) LIKE ? " +
                     "ORDER BY h.dia, h.hora_inicio";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + nombreDoctor + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String horaInicio = rs.getTime("hora_inicio").toString().substring(0, 5);
                String horaFin = rs.getTime("hora_fin").toString().substring(0, 5);
                
                HorarioDTO h = new HorarioDTO(
                    rs.getString("codigo"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("dia"),
                    horaInicio,
                    horaFin
                );
                lista.add(h);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar horarios por fecha
    public List<HorarioDTO> buscarPorFecha(Date fecha) {
        List<HorarioDTO> lista = new ArrayList<>();
        String sql = "SELECT h.codigo, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "h.dia, h.hora_inicio, h.hora_fin " +
                     "FROM horarios h " +
                     "JOIN doctores d ON h.doctor_codigo = d.codigo " +
                     "WHERE h.dia = ? " +
                     "ORDER BY h.hora_inicio";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(fecha.getTime()));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String horaInicio = rs.getTime("hora_inicio").toString().substring(0, 5);
                String horaFin = rs.getTime("hora_fin").toString().substring(0, 5);
                
                HorarioDTO h = new HorarioDTO(
                    rs.getString("codigo"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("dia"),
                    horaInicio,
                    horaFin
                );
                lista.add(h);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda por fecha: " + e.getMessage());
        }
        
        return lista;
    }

    // Verificar disponibilidad de doctor en fecha y hora específica
    public boolean verificarDisponibilidad(String nombreDoctor, Date fecha, String hora) {
        String sql = "SELECT COUNT(*) FROM horarios h " +
                     "JOIN doctores d ON h.doctor_codigo = d.codigo " +
                     "WHERE CONCAT(d.nombre, ' ', d.apellidos) = ? " +
                     "AND h.dia = ? AND ? BETWEEN h.hora_inicio AND h.hora_fin";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreDoctor);
            stmt.setDate(2, new java.sql.Date(fecha.getTime()));
            stmt.setTime(3, java.sql.Time.valueOf(hora + ":00"));
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar disponibilidad: " + e.getMessage());
        }
        
        return false;
    }
}