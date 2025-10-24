package Arrays;

import MODELO.clsDoctorDTO;
import DataBase.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class clsDoctorMetodos {

    // Generar código automático (D001, D002, ...)
    public String generarCodigo() {
        String sql = "SELECT codigo FROM doctores WHERE codigo LIKE 'D%' ORDER BY codigo DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo");
                int num = Integer.parseInt(ultimoCodigo.substring(1)) + 1;
                return String.format("D%03d", num);
            } else {
                return "D001";
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar código: " + e.getMessage());
            return "D001";
        }
    }

    // Validaciones
    public boolean validarSoloLetras(String texto) {
        return texto.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+");
    }

    public boolean validarDni(String dni) {
        return dni.matches("\\d{8}");
    }

    public boolean validarEmail(String email) {
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regex, email);
    }

    public boolean validarTelefono(String telefono) {
        return telefono.matches("\\d{9}");
    }

    public boolean validarCamposVacios(String... campos) {
        for (String c : campos) {
            if (c == null || c.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // Agregar doctor
    public boolean agregarDoctor(clsDoctorDTO doctor) {
        if (!validarCamposVacios(doctor.getNombre(), doctor.getApellidos(), doctor.getDni(), 
                                 doctor.getEmail(), doctor.getTelefono(), doctor.getDireccion(), 
                                 doctor.getEspecialidad())) {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos.");
            return false;
        }
        
        if (!validarSoloLetras(doctor.getNombre()) || !validarSoloLetras(doctor.getApellidos())) {
            JOptionPane.showMessageDialog(null, "Nombre y Apellidos solo deben contener letras.");
            return false;
        }
        
        if (!validarDni(doctor.getDni())) {
            JOptionPane.showMessageDialog(null, "DNI debe tener 8 dígitos numéricos.");
            return false;
        }
        
        if (!validarEmail(doctor.getEmail())) {
            JOptionPane.showMessageDialog(null, "Correo electrónico inválido.");
            return false;
        }
        
        if (!validarTelefono(doctor.getTelefono())) {
            JOptionPane.showMessageDialog(null, "Teléfono debe tener 9 dígitos numéricos.");
            return false;
        }

        String sql = "INSERT INTO doctores (codigo, nombre, apellidos, dni, email, telefono, direccion, especialidad) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, doctor.getCodigo());
            stmt.setString(2, doctor.getNombre());
            stmt.setString(3, doctor.getApellidos());
            stmt.setString(4, doctor.getDni());
            stmt.setString(5, doctor.getEmail());
            stmt.setString(6, doctor.getTelefono());
            stmt.setString(7, doctor.getDireccion());
            stmt.setString(8, doctor.getEspecialidad());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Doctor agregado correctamente.");
                return true;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                if (e.getMessage().contains("dni")) {
                    JOptionPane.showMessageDialog(null, "Error: El DNI ya está registrado.");
                } else if (e.getMessage().contains("email")) {
                    JOptionPane.showMessageDialog(null, "Error: El email ya está registrado.");
                } else {
                    JOptionPane.showMessageDialog(null, "Error: El código de doctor ya existe.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Error al agregar doctor: " + e.getMessage());
            }
        }
        return false;
    }

    // Modificar doctor
    public boolean modificarDoctor(clsDoctorDTO doctor) {
        String sql = "UPDATE doctores SET nombre=?, apellidos=?, dni=?, email=?, telefono=?, direccion=?, especialidad=? WHERE codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, doctor.getNombre());
            stmt.setString(2, doctor.getApellidos());
            stmt.setString(3, doctor.getDni());
            stmt.setString(4, doctor.getEmail());
            stmt.setString(5, doctor.getTelefono());
            stmt.setString(6, doctor.getDireccion());
            stmt.setString(7, doctor.getEspecialidad());
            stmt.setString(8, doctor.getCodigo());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Doctor modificado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Doctor no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar doctor: " + e.getMessage());
            return false;
        }
    }

    // Eliminar doctor
    public boolean eliminarDoctor(String codigo) {
        // Primero verificar si el doctor tiene citas asociadas
        String verificarSql = "SELECT COUNT(*) FROM citas_medicas WHERE doctor_codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement verificarStmt = conn.prepareStatement(verificarSql)) {
            
            verificarStmt.setString(1, codigo);
            ResultSet rs = verificarStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                int opcion = JOptionPane.showConfirmDialog(null, 
                    "Este doctor tiene citas asociadas. ¿Desea eliminarlo de todas formas?\n" +
                    "Esto también eliminará todas sus citas y horarios.", 
                    "Confirmar eliminación", 
                    JOptionPane.YES_NO_OPTION);
                
                if (opcion != JOptionPane.YES_OPTION) {
                    return false;
                }
            }
            
            String sql = "DELETE FROM doctores WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, codigo);
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(null, "Doctor eliminado correctamente.");
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Doctor no encontrado.");
                    return false;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar doctor: " + e.getMessage());
            return false;
        }
    }

    // Cargar tabla con todos los doctores
    public void cargarTabla(JTable tabla) {
        String[] columnas = {"Código", "Nombre", "Apellidos", "DNI", "Email", "Teléfono", "Dirección", "Especialidad"};
        DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM doctores ORDER BY codigo";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Object[] fila = {
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("email"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("especialidad")
                };
                modelo.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar doctores: " + e.getMessage());
        }
        
        tabla.setModel(modelo);
    }

    // Búsqueda por apellido con ordenamiento burbuja
    public ArrayList<clsDoctorDTO> buscarPorApellido(String apellido) {
        ArrayList<clsDoctorDTO> filtrados = new ArrayList<>();
        String sql = "SELECT * FROM doctores WHERE apellidos LIKE ? ORDER BY apellidos";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + apellido + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                clsDoctorDTO doc = new clsDoctorDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("email"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("especialidad")
                );
                filtrados.add(doc);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en búsqueda: " + e.getMessage());
        }
        
        return filtrados;
    }

    // Cargar tabla con lista filtrada
    public void cargarTablaFiltrada(JTable tabla, ArrayList<clsDoctorDTO> listaFiltrada) {
        String[] columnas = {"Código", "Nombre", "Apellidos", "DNI", "Email", "Teléfono", "Dirección", "Especialidad"};
        DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (clsDoctorDTO doc : listaFiltrada) {
            Object[] fila = {
                doc.getCodigo(),
                doc.getNombre(),
                doc.getApellidos(),
                doc.getDni(),
                doc.getEmail(),
                doc.getTelefono(),
                doc.getDireccion(),
                doc.getEspecialidad()
            };
            modelo.addRow(fila);
        }
        tabla.setModel(modelo);
    }

    // Obtener lista completa de doctores
    public ArrayList<clsDoctorDTO> getListaDoctores() {
        ArrayList<clsDoctorDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM doctores ORDER BY codigo";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                clsDoctorDTO doc = new clsDoctorDTO(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("email"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("especialidad")
                );
                lista.add(doc);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener doctores: " + e.getMessage());
        }
        
        return lista;
    }
}