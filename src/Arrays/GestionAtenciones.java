package Arrays;

import MODELO.AtencionCitaDTO;
import DataBase.DatabaseConnection;
import javax.swing.*;
import java.sql.*;
import java.util.*;

public class GestionAtenciones {

    // Agregar atención
    public boolean agregarAtencion(AtencionCitaDTO atencion) {
        // Validar que la cita existe
        if (!existeCita(atencion.getCodigoCita())) {
            JOptionPane.showMessageDialog(null, "La cita especificada no existe.");
            return false;
        }

        String sql = "INSERT INTO atenciones_citas (cita_codigo, diagnostico, tratamiento, observacion, estado, fecha_atencion) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, atencion.getCodigoCita());
            stmt.setString(2, atencion.getDiagnostico());
            stmt.setString(3, atencion.getTratamiento());
            stmt.setString(4, atencion.getObservacion());
            stmt.setString(5, atencion.getEstado());
            
            if (atencion.getFechaAtencion() != null) {
                stmt.setTimestamp(6, new Timestamp(atencion.getFechaAtencion().getTime()));
            } else {
                stmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            }
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                // Actualizar estado de la cita a "Atendida"
                actualizarEstadoCita(atencion.getCodigoCita(), "Atendida");
                JOptionPane.showMessageDialog(null, "Atención registrada correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                JOptionPane.showMessageDialog(null, "La atención para esta cita ya está registrada.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar atención: " + e.getMessage());
            }
        }
        return false;
    }

    // Verificar si existe la cita
    private boolean existeCita(String codigoCita) {
        String sql = "SELECT COUNT(*) FROM citas_medicas WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoCita);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar cita: " + e.getMessage());
        }
        return false;
    }

    // Actualizar estado de cita
    private void actualizarEstadoCita(String codigoCita, String nuevoEstado) {
        String sql = "UPDATE citas_medicas SET estado = ? WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoEstado);
            stmt.setString(2, codigoCita);
            stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar estado de cita: " + e.getMessage());
        }
    }

    // Modificar atención
    public boolean modificarAtencion(AtencionCitaDTO atencion) {
        String sql = "UPDATE atenciones_citas SET diagnostico=?, tratamiento=?, observacion=?, estado=?, fecha_atencion=? WHERE cita_codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, atencion.getDiagnostico());
            stmt.setString(2, atencion.getTratamiento());
            stmt.setString(3, atencion.getObservacion());
            stmt.setString(4, atencion.getEstado());
            
            if (atencion.getFechaAtencion() != null) {
                stmt.setTimestamp(5, new Timestamp(atencion.getFechaAtencion().getTime()));
            } else {
                stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            }
            
            stmt.setString(6, atencion.getCodigoCita());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Atención modificada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Atención no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar atención: " + e.getMessage());
            return false;
        }
    }

    // Eliminar atención
    public boolean eliminarAtencion(String codigoCita) {
        String sql = "DELETE FROM atenciones_citas WHERE cita_codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoCita);
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                // Actualizar estado de la cita de vuelta a "Pendiente"
                actualizarEstadoCita(codigoCita, "Pendiente");
                JOptionPane.showMessageDialog(null, "Atención eliminada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Atención no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar atención: " + e.getMessage());
            return false;
        }
    }

    // Obtener lista de atenciones
    public ArrayList<AtencionCitaDTO> getListaAtenciones() {
        ArrayList<AtencionCitaDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM atenciones_citas ORDER BY fecha_atencion DESC";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                AtencionCitaDTO atencion = new AtencionCitaDTO(
                    rs.getString("cita_codigo"),
                    rs.getString("diagnostico"),
                    rs.getString("tratamiento"),
                    rs.getString("observacion"),
                    rs.getString("estado"),
                    rs.getTimestamp("fecha_atencion")
                );
                lista.add(atencion);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener atenciones: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar atención por código de cita
    public AtencionCitaDTO buscarPorCodigo(String codigoCita) {
        String sql = "SELECT * FROM atenciones_citas WHERE cita_codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoCita);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new AtencionCitaDTO(
                    rs.getString("cita_codigo"),
                    rs.getString("diagnostico"),
                    rs.getString("tratamiento"),
                    rs.getString("observacion"),
                    rs.getString("estado"),
                    rs.getTimestamp("fecha_atencion")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar atención: " + e.getMessage());
        }
        
        return null;
    }

    // Buscar atenciones por estado
    public ArrayList<AtencionCitaDTO> buscarPorEstado(String estado) {
        ArrayList<AtencionCitaDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM atenciones_citas WHERE estado = ? ORDER BY fecha_atencion DESC";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, estado);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                AtencionCitaDTO atencion = new AtencionCitaDTO(
                    rs.getString("cita_codigo"),
                    rs.getString("diagnostico"),
                    rs.getString("tratamiento"),
                    rs.getString("observacion"),
                    rs.getString("estado"),
                    rs.getTimestamp("fecha_atencion")
                );
                lista.add(atencion);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda por estado: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar atenciones por fecha
    public ArrayList<AtencionCitaDTO> buscarPorFecha(java.util.Date fecha) {
        ArrayList<AtencionCitaDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM atenciones_citas WHERE DATE(fecha_atencion) = ? ORDER BY fecha_atencion DESC";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(fecha.getTime()));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                AtencionCitaDTO atencion = new AtencionCitaDTO(
                    rs.getString("cita_codigo"),
                    rs.getString("diagnostico"),
                    rs.getString("tratamiento"),
                    rs.getString("observacion"),
                    rs.getString("estado"),
                    rs.getTimestamp("fecha_atencion")
                );
                lista.add(atencion);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda por fecha: " + e.getMessage());
        }
        
        return lista;
    }

    // Obtener atenciones con información de la cita
    public ArrayList<Map<String, Object>> getAtencionesConDetalles() {
        ArrayList<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT ac.*, cm.fecha as fecha_cita, cm.hora as hora_cita, " +
                     "CONCAT(p.nombre, ' ', p.apellido) as paciente_nombre, " +
                     "CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "cm.especialidad " +
                     "FROM atenciones_citas ac " +
                     "JOIN citas_medicas cm ON ac.cita_codigo = cm.codigo " +
                     "JOIN pacientes p ON cm.paciente_codigo = p.codigo " +
                     "JOIN doctores d ON cm.doctor_codigo = d.codigo " +
                     "ORDER BY ac.fecha_atencion DESC";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, Object> atencionDetalle = new HashMap<>();
                atencionDetalle.put("codigoCita", rs.getString("cita_codigo"));
                atencionDetalle.put("diagnostico", rs.getString("diagnostico"));
                atencionDetalle.put("tratamiento", rs.getString("tratamiento"));
                atencionDetalle.put("observacion", rs.getString("observacion"));
                atencionDetalle.put("estado", rs.getString("estado"));
                atencionDetalle.put("fechaAtencion", rs.getTimestamp("fecha_atencion"));
                atencionDetalle.put("fechaCita", rs.getDate("fecha_cita"));
                atencionDetalle.put("horaCita", rs.getTime("hora_cita").toString().substring(0, 5));
                atencionDetalle.put("pacienteNombre", rs.getString("paciente_nombre"));
                atencionDetalle.put("doctorNombre", rs.getString("doctor_nombre"));
                atencionDetalle.put("especialidad", rs.getString("especialidad"));
                
                lista.add(atencionDetalle);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener atenciones con detalles: " + e.getMessage());
        }
        
        return lista;
    }

    // Verificar si una cita ya tiene atención registrada
    public boolean tieneAtencionRegistrada(String codigoCita) {
        String sql = "SELECT COUNT(*) FROM atenciones_citas WHERE cita_codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoCita);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar atención: " + e.getMessage());
        }
        return false;
    }
}