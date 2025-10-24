 package Arrays;

import MODELO.EspecialidadDTO;
import DataBase.DatabaseConnection; 
import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class EspecialidadesArray {

    // Generar código automático (E001, E002, ...)
    public String generarCodigo() {
        String sql = "SELECT codigo FROM especialidades WHERE codigo LIKE 'E%' ORDER BY codigo DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo");
                int num = Integer.parseInt(ultimoCodigo.substring(1)) + 1;
                return String.format("E%03d", num);
            } else {
                return "E001";
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar código: " + e.getMessage());
            return "E001";
        }
    }

    // Agregar especialidad
    public boolean agregarEspecialidad(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre de la especialidad no puede estar vacío.");
            return false;
        }

        String codigo = generarCodigo();
        String sql = "INSERT INTO especialidades (codigo, nombre) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            stmt.setString(2, nombre.trim());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Especialidad agregada correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                JOptionPane.showMessageDialog(null, "La especialidad ya existe.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar especialidad: " + e.getMessage());
            }
        }
        return false;
    }

    // Modificar especialidad
    public boolean modificarEspecialidad(String codigo, String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre de la especialidad no puede estar vacío.");
            return false;
        }

        String sql = "UPDATE especialidades SET nombre = ? WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoNombre.trim());
            stmt.setString(2, codigo);
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Especialidad modificada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Especialidad no encontrada.");
                return false;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "Ya existe una especialidad con ese nombre.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al modificar especialidad: " + e.getMessage());
            }
            return false;
        }
    }

    // Eliminar especialidad
    public boolean eliminarEspecialidad(String codigo) {
        // Verificar si hay doctores o citas asociadas
        String verificarSql = "SELECT COUNT(*) as total FROM doctores WHERE especialidad = " +
                             "(SELECT nombre FROM especialidades WHERE codigo = ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement verificarStmt = conn.prepareStatement(verificarSql)) {
            
            verificarStmt.setString(1, codigo);
            ResultSet rs = verificarStmt.executeQuery();
            
            if (rs.next() && rs.getInt("total") > 0) {
                JOptionPane.showMessageDialog(null, 
                    "No se puede eliminar la especialidad porque tiene doctores asociados.");
                return false;
            }

            String sql = "DELETE FROM especialidades WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, codigo);
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(null, "Especialidad eliminada correctamente.");
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Especialidad no encontrada.");
                    return false;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar especialidad: " + e.getMessage());
            return false;
        }
    }

    // Cargar datos en tabla
    public void cargarTabla(javax.swing.JTable tabla) {
        String[] columnas = {"Código", "Especialidad"};
        DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM especialidades ORDER BY codigo";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Object[] fila = {
                    rs.getString("codigo"), 
                    rs.getString("nombre")
                };
                modelo.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar especialidades: " + e.getMessage());
        }
        
        tabla.setModel(modelo);
    }

    // Obtener lista de especialidades
    public ArrayList<EspecialidadDTO> getListaEspecialidades() {
        ArrayList<EspecialidadDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM especialidades ORDER BY nombre";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                EspecialidadDTO esp = new EspecialidadDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre")
                );
                lista.add(esp);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener especialidades: " + e.getMessage());
        }
        
        return lista;
    }

    // Obtener especialidad por código
    public EspecialidadDTO obtenerEspecialidad(String codigo) {
        String sql = "SELECT * FROM especialidades WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new EspecialidadDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener especialidad: " + e.getMessage());
        }
        
        return null;
    }

    // Verificar si existe especialidad por nombre
    public boolean existeEspecialidad(String nombre) {
        String sql = "SELECT COUNT(*) as total FROM especialidades WHERE LOWER(nombre) = LOWER(?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombre.trim());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar especialidad: " + e.getMessage());
        }
        
        return false;
    }
}