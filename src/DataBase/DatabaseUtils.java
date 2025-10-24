package DataBase;
/**
 @author rogger
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Clase de utilidades para operaciones comunes de base de datos
 */
public class DatabaseUtils {
    
    /**
     * Ejecuta una consulta SELECT y devuelve ResultSet
     */
    public static ResultSet executeQuery(String sql, Object... params) {
        try {
            Connection conn = DatabaseConnection.ensureConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            // Setear parámetros
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            
            return stmt.executeQuery();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en consulta: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Ejecuta una consulta INSERT, UPDATE o DELETE
     */
    public static int executeUpdate(String sql, Object... params) {
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Setear parámetros
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en operación: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Obtiene lista de especialidades para ComboBox
     */
    public static List<String> getNombresEspecialidades() {
        List<String> especialidades = new ArrayList<>();
        String sql = "SELECT nombre FROM especialidades ORDER BY nombre";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                especialidades.add(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener especialidades: " + e.getMessage());
        }
        
        return especialidades;
    }
    
    /**
     * Obtiene lista de doctores para ComboBox
     */
    public static List<String> getNombresDoctores() {
        List<String> doctores = new ArrayList<>();
        String sql = "SELECT CONCAT(nombre, ' ', apellidos) as nombre_completo FROM doctores ORDER BY nombre, apellidos";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                doctores.add(rs.getString("nombre_completo"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener doctores: " + e.getMessage());
        }
        
        return doctores;
    }
    
    /**
     * Obtiene lista de pacientes para ComboBox
     */
    public static List<String> getNombresPacientes() {
        List<String> pacientes = new ArrayList<>();
        String sql = "SELECT CONCAT(nombre, ' ', apellido) as nombre_completo FROM pacientes ORDER BY nombre, apellido";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                pacientes.add(rs.getString("nombre_completo"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener pacientes: " + e.getMessage());
        }
        
        return pacientes;
    }
    
    /**
     * Obtiene doctores filtrados por especialidad
     */
    public static List<String> getDoctoresPorEspecialidad(String especialidad) {
        List<String> doctores = new ArrayList<>();
        String sql = "SELECT CONCAT(nombre, ' ', apellidos) as nombre_completo FROM doctores WHERE especialidad = ? ORDER BY nombre, apellidos";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, especialidad);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                doctores.add(rs.getString("nombre_completo"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener doctores por especialidad: " + e.getMessage());
        }
        
        return doctores;
    }
    
    /**
     * Verificar si existe duplicado en cualquier tabla
     */
    public static boolean existeDuplicado(String tabla, String campo, String valor, String campoExcluir, String valorExcluir) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ");
        sql.append(tabla).append(" WHERE ").append(campo).append(" = ?");
        
        if (campoExcluir != null && valorExcluir != null) {
            sql.append(" AND ").append(campoExcluir).append(" != ?");
        }
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            stmt.setString(1, valor);
            if (campoExcluir != null && valorExcluir != null) {
                stmt.setString(2, valorExcluir);
            }
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar duplicado: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Obtener próximo número para generar códigos automáticos
     */
    public static int getProximoNumero(String tabla, String campo, String prefijo) {
        String sql = "SELECT MAX(CAST(SUBSTRING(" + campo + ", 2) AS SIGNED)) as max_num FROM " + tabla + " WHERE " + campo + " LIKE ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, prefijo + "%");
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Integer maxNum = rs.getObject("max_num", Integer.class);
                return (maxNum != null) ? maxNum + 1 : 1;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener próximo número: " + e.getMessage());
        }
        
        return 1;
    }
    
    /**
     * Limpiar recursos de ResultSet y PreparedStatement
     */
    public static void closeResources(ResultSet rs, PreparedStatement stmt) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cerrar recursos: " + e.getMessage());
        }
    }
    
    /**
     * Inicializar datos por defecto si no existen
     */
    public static void inicializarDatos() {
        // Verificar si existen especialidades
        String sql = "SELECT COUNT(*) FROM especialidades";
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next() && rs.getInt(1) == 0) {
                // Insertar especialidades por defecto
                String insertEsp = "INSERT INTO especialidades (codigo, nombre) VALUES (?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertEsp)) {
                    String[][] especialidades = {
                        {"E001", "Cardiología"},
                        {"E002", "Neurología"}, 
                        {"E003", "Pediatría"},
                        {"E004", "Ginecología"},
                        {"E005", "Traumatología"},
                        {"E006", "Medicina General"},
                        {"E007", "Dermatología"},
                        {"E008", "Oftalmología"}
                    };
                    
                    for (String[] esp : especialidades) {
                        insertStmt.setString(1, esp[0]);
                        insertStmt.setString(2, esp[1]);
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al inicializar datos: " + e.getMessage());
        }
    }
    
    /**
     * Backup básico de datos (exportar como SQL)
     */
    public static void exportarBackup(String rutaArchivo) {
        // Esta funcionalidad requeriría librerías adicionales para generar SQL
        // Por simplicidad, solo mostramos el mensaje
        JOptionPane.showMessageDialog(null, 
            "Para realizar backup completo, use herramientas como mysqldump:\n" +
            "mysqldump -u root -p sistema_medico > backup.sql");
    }
    
    /**
     * Obtener estadísticas generales del sistema
     */
    public static String obtenerEstadisticas() {
        StringBuilder stats = new StringBuilder();
        stats.append("=== ESTADÍSTICAS DEL SISTEMA ===\n\n");
        
        String[] consultas = {
            "SELECT COUNT(*) as total FROM doctores",
            "SELECT COUNT(*) as total FROM pacientes", 
            "SELECT COUNT(*) as total FROM especialidades",
            "SELECT COUNT(*) as total FROM citas_medicas",
            "SELECT COUNT(*) as total FROM atenciones_citas",
            "SELECT COUNT(*) as total FROM horarios",
            "SELECT COUNT(*) as total FROM usuarios"
        };
        
        String[] nombres = {
            "Doctores registrados",
            "Pacientes registrados",
            "Especialidades disponibles", 
            "Citas médicas registradas",
            "Atenciones realizadas",
            "Horarios programados",
            "Usuarios del sistema"
        };
        
        try (Connection conn = DatabaseConnection.ensureConnection()) {
            for (int i = 0; i < consultas.length; i++) {
                try (PreparedStatement stmt = conn.prepareStatement(consultas[i]);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    if (rs.next()) {
                        stats.append(nombres[i]).append(": ").append(rs.getInt("total")).append("\n");
                    }
                }
            }
        } catch (SQLException e) {
            stats.append("Error al obtener estadísticas: ").append(e.getMessage());
        }
        
        return stats.toString();
    }

    public boolean validarCampoVacio(String nombre) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean validarSoloLetras(String nombre) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean validarDni(String dni) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean validarTelefono(String telefono) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean validarEmail(String gmail) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}