
package Arrays;

import MODELO.CitaMedicaDTO;
import DataBase.DatabaseConnection;
import javax.swing.*;
import java.sql.*;
import java.util.*;
import java.util.Date;

public class GestionCitas {

    // Generar código automático C001, C002...
    public String generarCodigo() {
        String sql = "SELECT codigo FROM citas_medicas WHERE codigo LIKE 'C%' ORDER BY codigo DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo");
                int num = Integer.parseInt(ultimoCodigo.substring(1)) + 1;
                return String.format("C%03d", num);
            } else {
                return "C001";
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar código: " + e.getMessage());
            return "C001";
        }
    }

    // Validar y agregar cita
    public boolean agregarCita(CitaMedicaDTO cita) {
        // Verificar que paciente existe
        if (!existePaciente(cita.getPaciente())) {
            JOptionPane.showMessageDialog(null, "El paciente especificado no existe.");
            return false;
        }

        // Verificar que doctor existe
        if (!existeDoctor(cita.getDoctor())) {
            JOptionPane.showMessageDialog(null, "El doctor especificado no existe.");
            return false;
        }

        // Verificar que especialidad existe
        if (!existeEspecialidad(cita.getEspecialidad())) {
            JOptionPane.showMessageDialog(null, "La especialidad especificada no existe.");
            return false;
        }

        String sql = "INSERT INTO citas_medicas (codigo, paciente_codigo, especialidad, doctor_codigo, fecha, hora, motivo, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String codigoPaciente = obtenerCodigoPaciente(cita.getPaciente());
            String codigoDoctor = obtenerCodigoDoctor(cita.getDoctor());
            
            stmt.setString(1, cita.getCodigo());
            stmt.setString(2, codigoPaciente);
            stmt.setString(3, cita.getEspecialidad());
            stmt.setString(4, codigoDoctor);
            stmt.setDate(5, new java.sql.Date(cita.getFecha().getTime()));
            stmt.setTime(6, java.sql.Time.valueOf(cita.getHora() + ":00"));
            stmt.setString(7, cita.getMotivo());
            stmt.setString(8, cita.getEstado());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Cita agregada correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                if (e.getMessage().contains("unique_cita")) {
                    JOptionPane.showMessageDialog(null, "Ya existe una cita para este paciente, doctor, fecha y hora.");
                } else {
                    JOptionPane.showMessageDialog(null, "El código de cita ya está registrado.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar cita: " + e.getMessage());
            }
        }
        return false;
    }

    // Verificar si existe paciente por nombre completo
    private boolean existePaciente(String nombreCompleto) {
        String sql = "SELECT COUNT(*) FROM pacientes WHERE CONCAT(nombre, ' ', apellido) = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreCompleto);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar paciente: " + e.getMessage());
        }
        return false;
    }

    // Verificar si existe doctor por nombre completo
    private boolean existeDoctor(String nombreCompleto) {
        String sql = "SELECT COUNT(*) FROM doctores WHERE CONCAT(nombre, ' ', apellidos) = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreCompleto);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar doctor: " + e.getMessage());
        }
        return false;
    }

    // Verificar si existe especialidad por nombre
    private boolean existeEspecialidad(String nombreEspecialidad) {
        String sql = "SELECT COUNT(*) FROM especialidades WHERE nombre = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreEspecialidad);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar especialidad: " + e.getMessage());
        }
        return false;
    }

    // Obtener código de paciente por nombre completo
    private String obtenerCodigoPaciente(String nombreCompleto) {
        String sql = "SELECT codigo FROM pacientes WHERE CONCAT(nombre, ' ', apellido) = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombreCompleto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("codigo");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener código de paciente: " + e.getMessage());
        }
        return null;
    }

    // Obtener código de doctor por nombre completo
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
            JOptionPane.showMessageDialog(null, "Error al obtener código de doctor: " + e.getMessage());
        }
        return null;
    }

    // Modificar cita
    public boolean modificarCita(CitaMedicaDTO cita) {
        String sql = "UPDATE citas_medicas SET paciente_codigo=?, especialidad=?, doctor_codigo=?, fecha=?, hora=?, motivo=?, estado=? WHERE codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String codigoPaciente = obtenerCodigoPaciente(cita.getPaciente());
            String codigoDoctor = obtenerCodigoDoctor(cita.getDoctor());
            
            if (codigoPaciente == null || codigoDoctor == null) {
                JOptionPane.showMessageDialog(null, "No se pudieron encontrar los códigos de paciente o doctor.");
                return false;
            }
            
            stmt.setString(1, codigoPaciente);
            stmt.setString(2, cita.getEspecialidad());
            stmt.setString(3, codigoDoctor);
            stmt.setDate(4, new java.sql.Date(cita.getFecha().getTime()));
            stmt.setTime(5, java.sql.Time.valueOf(cita.getHora() + ":00"));
            stmt.setString(6, cita.getMotivo());
            stmt.setString(7, cita.getEstado());
            stmt.setString(8, cita.getCodigo());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Cita modificada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Cita no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar cita: " + e.getMessage());
            return false;
        }
    }

    // Eliminar cita
    public boolean eliminarCita(String codigo) {
        String sql = "DELETE FROM citas_medicas WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Cita eliminada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Cita no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar cita: " + e.getMessage());
            return false;
        }
    }

    // Obtener lista de citas
    public ArrayList<CitaMedicaDTO> getListaCitas() {
        ArrayList<CitaMedicaDTO> lista = new ArrayList<>();
        String sql = "SELECT cm.codigo, CONCAT(p.nombre, ' ', p.apellido) as paciente_nombre, " +
                     "cm.especialidad, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "cm.fecha, cm.hora, cm.motivo, cm.estado " +
                     "FROM citas_medicas cm " +
                     "JOIN pacientes p ON cm.paciente_codigo = p.codigo " +
                     "JOIN doctores d ON cm.doctor_codigo = d.codigo " +
                     "ORDER BY cm.fecha, cm.hora";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String hora = rs.getTime("hora").toString().substring(0, 5); // HH:mm
                
                CitaMedicaDTO cita = new CitaMedicaDTO(
                    rs.getString("codigo"),
                    rs.getString("paciente_nombre"),
                    rs.getString("especialidad"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("fecha"),
                    hora,
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
                lista.add(cita);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener citas: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar cita por código
    public CitaMedicaDTO buscarPorCodigo(String codigo) {
        String sql = "SELECT cm.codigo, CONCAT(p.nombre, ' ', p.apellido) as paciente_nombre, " +
                     "cm.especialidad, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "cm.fecha, cm.hora, cm.motivo, cm.estado " +
                     "FROM citas_medicas cm " +
                     "JOIN pacientes p ON cm.paciente_codigo = p.codigo " +
                     "JOIN doctores d ON cm.doctor_codigo = d.codigo " +
                     "WHERE cm.codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String hora = rs.getTime("hora").toString().substring(0, 5);
                
                return new CitaMedicaDTO(
                    rs.getString("codigo"),
                    rs.getString("paciente_nombre"),
                    rs.getString("especialidad"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("fecha"),
                    hora,
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar cita: " + e.getMessage());
        }
        
        return null;
    }

    // Buscar citas por estado
    public ArrayList<CitaMedicaDTO> buscarPorEstado(String estado) {
        ArrayList<CitaMedicaDTO> lista = new ArrayList<>();
        String sql = "SELECT cm.codigo, CONCAT(p.nombre, ' ', p.apellido) as paciente_nombre, " +
                     "cm.especialidad, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "cm.fecha, cm.hora, cm.motivo, cm.estado " +
                     "FROM citas_medicas cm " +
                     "JOIN pacientes p ON cm.paciente_codigo = p.codigo " +
                     "JOIN doctores d ON cm.doctor_codigo = d.codigo " +
                     "WHERE cm.estado = ? " +
                     "ORDER BY cm.fecha, cm.hora";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, estado);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String hora = rs.getTime("hora").toString().substring(0, 5);
                
                CitaMedicaDTO cita = new CitaMedicaDTO(
                    rs.getString("codigo"),
                    rs.getString("paciente_nombre"),
                    rs.getString("especialidad"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("fecha"),
                    hora,
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
                lista.add(cita);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda por estado: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar citas por fecha
    public ArrayList<CitaMedicaDTO> buscarPorFecha(Date fecha) {
        ArrayList<CitaMedicaDTO> lista = new ArrayList<>();
        String sql = "SELECT cm.codigo, CONCAT(p.nombre, ' ', p.apellido) as paciente_nombre, " +
                     "cm.especialidad, CONCAT(d.nombre, ' ', d.apellidos) as doctor_nombre, " +
                     "cm.fecha, cm.hora, cm.motivo, cm.estado " +
                     "FROM citas_medicas cm " +
                     "JOIN pacientes p ON cm.paciente_codigo = p.codigo " +
                     "JOIN doctores d ON cm.doctor_codigo = d.codigo " +
                     "WHERE cm.fecha = ? " +
                     "ORDER BY cm.hora";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(fecha.getTime()));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String hora = rs.getTime("hora").toString().substring(0, 5);
                
                CitaMedicaDTO cita = new CitaMedicaDTO(
                    rs.getString("codigo"),
                    rs.getString("paciente_nombre"),
                    rs.getString("especialidad"),
                    rs.getString("doctor_nombre"),
                    rs.getDate("fecha"),
                    hora,
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
                lista.add(cita);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda por fecha: " + e.getMessage());
        }
        
        return lista;
    }

    // Cambiar estado de cita
    public boolean cambiarEstado(String codigo, String nuevoEstado) {
        String sql = "UPDATE citas_medicas SET estado = ? WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoEstado);
            stmt.setString(2, codigo);
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Estado de cita actualizado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Cita no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cambiar estado: " + e.getMessage());
            return false;
        }
    }
}