package Arrays;

import MODELO.PacienteDTO;
import DataBase.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GestorPacientes {

    // Genera código automático tipo P001, P002, ...
    public String generarCodigo() {
        String sql = "SELECT codigo FROM pacientes WHERE codigo LIKE 'P%' ORDER BY codigo DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo");
                int num = Integer.parseInt(ultimoCodigo.substring(1)) + 1;
                return String.format("P%03d", num);
            } else {
                return "P001";
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar código: " + e.getMessage());
            return "P001";
        }
    }

    // Agregar paciente
    public boolean agregarPaciente(PacienteDTO p) {
        String sql = "INSERT INTO pacientes (codigo, nombre, apellido, dni, gmail, genero, edad, telefono, direccion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, p.getCodigo());
            stmt.setString(2, p.getNombre());
            stmt.setString(3, p.getApellido());
            stmt.setString(4, p.getDni());
            stmt.setString(5, p.getGmail());
            stmt.setString(6, p.getGenero());
            stmt.setInt(7, p.getEdad());
            stmt.setString(8, p.getTelefono());
            stmt.setString(9, p.getDireccion());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Paciente agregado correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                if (e.getMessage().contains("dni")) {
                    JOptionPane.showMessageDialog(null, "Error: El DNI ya está registrado.");
                } else {
                    JOptionPane.showMessageDialog(null, "Error: El código de paciente ya existe.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar paciente: " + e.getMessage());
            }
        }
        return false;
    }

    // Actualizar paciente
    public boolean actualizarPaciente(PacienteDTO pActualizado) {
        String sql = "UPDATE pacientes SET nombre=?, apellido=?, dni=?, gmail=?, genero=?, edad=?, telefono=?, direccion=? WHERE codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pActualizado.getNombre());
            stmt.setString(2, pActualizado.getApellido());
            stmt.setString(3, pActualizado.getDni());
            stmt.setString(4, pActualizado.getGmail());
            stmt.setString(5, pActualizado.getGenero());
            stmt.setInt(6, pActualizado.getEdad());
            stmt.setString(7, pActualizado.getTelefono());
            stmt.setString(8, pActualizado.getDireccion());
            stmt.setString(9, pActualizado.getCodigo());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Paciente actualizado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Paciente no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "Error: El DNI ya está registrado por otro paciente.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al actualizar paciente: " + e.getMessage());
            }
            return false;
        }
    }

    // Eliminar paciente
    public boolean eliminarPaciente(String codigo) {
        // Verificar si el paciente tiene citas asociadas
        String verificarSql = "SELECT COUNT(*) FROM citas_medicas WHERE paciente_codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement verificarStmt = conn.prepareStatement(verificarSql)) {
            
            verificarStmt.setString(1, codigo);
            ResultSet rs = verificarStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                int opcion = JOptionPane.showConfirmDialog(null, 
                    "Este paciente tiene citas asociadas. ¿Desea eliminarlo de todas formas?\n" +
                    "Esto también eliminará todas sus citas.", 
                    "Confirmar eliminación", 
                    JOptionPane.YES_NO_OPTION);
                
                if (opcion != JOptionPane.YES_OPTION) {
                    return false;
                }
            }

            String sql = "DELETE FROM pacientes WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, codigo);
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(null, "Paciente eliminado correctamente.");
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Paciente no encontrado.");
                    return false;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar paciente: " + e.getMessage());
            return false;
        }
    }

    // Obtener lista de pacientes
    public List<PacienteDTO> getListaPacientes() {
        List<PacienteDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM pacientes ORDER BY codigo";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                PacienteDTO p = new PacienteDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("dni"),
                    rs.getString("gmail"),
                    rs.getString("genero"),
                    rs.getInt("edad"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener pacientes: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar paciente por código
    public PacienteDTO buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM pacientes WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new PacienteDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("dni"),
                    rs.getString("gmail"),
                    rs.getString("genero"),
                    rs.getInt("edad"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar paciente: " + e.getMessage());
        }
        
        return null;
    }

    // Buscar pacientes por nombre o apellido
    public List<PacienteDTO> buscarPorNombre(String nombre) {
        List<PacienteDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM pacientes WHERE nombre LIKE ? OR apellido LIKE ? ORDER BY nombre, apellido";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String busqueda = "%" + nombre + "%";
            stmt.setString(1, busqueda);
            stmt.setString(2, busqueda);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                PacienteDTO p = new PacienteDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("dni"),
                    rs.getString("gmail"),
                    rs.getString("genero"),
                    rs.getInt("edad"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda: " + e.getMessage());
        }
        
        return lista;
    }

    // Buscar paciente por DNI
    public PacienteDTO buscarPorDni(String dni) {
        String sql = "SELECT * FROM pacientes WHERE dni = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dni);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new PacienteDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("dni"),
                    rs.getString("gmail"),
                    rs.getString("genero"),
                    rs.getInt("edad"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar paciente por DNI: " + e.getMessage());
        }
        
        return null;
    }

    // Verificar si existe DNI
    public boolean existeDni(String dni, String codigoExcluir) {
        String sql;
        if (codigoExcluir != null) {
            sql = "SELECT COUNT(*) FROM pacientes WHERE dni = ? AND codigo != ?";
        } else {
            sql = "SELECT COUNT(*) FROM pacientes WHERE dni = ?";
        }
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dni);
            if (codigoExcluir != null) {
                stmt.setString(2, codigoExcluir);
            }
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar DNI: " + e.getMessage());
        }
        
        return false;
    }
}