package Arrays;

import MODELO.UsuarioDTO;
import DataBase.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

public class Usuarios {

    // Validaciones
    public boolean validarCamposVacios(String... campos) {
        for (String c : campos) {
            if (c == null || c.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public boolean validarSoloLetras(String texto) {
        return texto.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+");
    }

    public boolean validarDni(String dni) {
        return dni.matches("\\d{8}");
    }

    public boolean validarCorreo(String correo) {
        String regexCorreo = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regexCorreo, correo);
    }

    public boolean validarContrasena(String contrasena) {
        return contrasena.length() >= 8;
    }

    // Generar usuario: primera letra nombre + primer apellido (todo en minúscula)
    public String generarUsuario(String nombre, String apellidos) {
        if (nombre.isEmpty() || apellidos.isEmpty()) return "";
        String primeraLetraNombre = nombre.substring(0,1).toLowerCase();
        String primerApellido = apellidos.split(" ")[0].toLowerCase();
        String usuarioGenerado = primeraLetraNombre + primerApellido;

        // Verificar si existe usuario igual y agregar número incremental si es necesario
        int contador = 1;
        String usuarioFinal = usuarioGenerado;
        while (existeUsuario(usuarioFinal)) {
            usuarioFinal = usuarioGenerado + contador;
            contador++;
        }
        return usuarioFinal;
    }

    // Verificar si usuario ya existe
    public boolean existeUsuario(String usuario) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(usuario) = LOWER(?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar usuario: " + e.getMessage());
        }
        
        return false;
    }

    // Verificar si DNI ya existe
    public boolean existeDni(String dni) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE dni = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dni);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar DNI: " + e.getMessage());
        }
        
        return false;
    }

    // Verificar si correo ya existe
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, correo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar correo: " + e.getMessage());
        }
        
        return false;
    }

    // Registrar usuario
    public boolean registrarUsuario(String nombre, String apellidos, String dni, String correo, String rol, String contrasena) {
        if (!validarCamposVacios(nombre, apellidos, dni, correo, rol, contrasena)) {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos.");
            return false;
        }
        if (!validarSoloLetras(nombre) || !validarSoloLetras(apellidos)) {
            JOptionPane.showMessageDialog(null, "Nombre y Apellidos solo deben contener letras.");
            return false;
        }
        if (!validarDni(dni)) {
            JOptionPane.showMessageDialog(null, "DNI debe tener 8 dígitos numéricos.");
            return false;
        }
        if (existeDni(dni)) {
            JOptionPane.showMessageDialog(null, "El DNI ya está registrado.");
            return false;
        }
        if (!validarCorreo(correo)) {
            JOptionPane.showMessageDialog(null, "Correo electrónico inválido.");
            return false;
        }
        if (existeCorreo(correo)) {
            JOptionPane.showMessageDialog(null, "El correo electrónico ya está registrado.");
            return false;
        }
        if (!validarContrasena(contrasena)) {
            JOptionPane.showMessageDialog(null, "Contraseña debe tener mínimo 8 caracteres.");
            return false;
        }

        String usuarioGenerado = generarUsuario(nombre, apellidos);
        if (usuarioGenerado.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Error al generar usuario.");
            return false;
        }

        String sql = "INSERT INTO usuarios (nombre, apellidos, dni, correo, rol, usuario, contrasena) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombre);
            stmt.setString(2, apellidos);
            stmt.setString(3, dni);
            stmt.setString(4, correo);
            stmt.setString(5, rol);
            stmt.setString(6, usuarioGenerado);
            stmt.setString(7, contrasena); // En producción, usar hash de la contraseña
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Usuario registrado con éxito.\nUsuario generado: " + usuarioGenerado);
                return true;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar usuario: " + e.getMessage());
        }
        
        return false;
    }

    // Método para obtener usuario por nombre de usuario (para login)
    public UsuarioDTO obtenerUsuarioPorUsuario(String usuario) {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND activo = true";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new UsuarioDTO(
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("correo"),
                    rs.getString("rol"),
                    rs.getString("usuario"),
                    rs.getString("contrasena")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener usuario: " + e.getMessage());
        }
        
        return null;
    }

    // Validar login
    public UsuarioDTO validarLogin(String usuario, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contrasena = ? AND activo = true";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario);
            stmt.setString(2, contrasena); // En producción, comparar con hash
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new UsuarioDTO(
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("correo"),
                    rs.getString("rol"),
                    rs.getString("usuario"),
                    rs.getString("contrasena")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al validar login: " + e.getMessage());
        }
        
        return null;
    }

    // Obtener todos los usuarios
    public ArrayList<UsuarioDTO> obtenerTodosLosUsuarios() {
        ArrayList<UsuarioDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE activo = true ORDER BY nombre, apellidos";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                UsuarioDTO u = new UsuarioDTO(
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("correo"),
                    rs.getString("rol"),
                    rs.getString("usuario"),
                    rs.getString("contrasena")
                );
                lista.add(u);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener usuarios: " + e.getMessage());
        }
        
        return lista;
    }

    // Actualizar usuario
    public boolean actualizarUsuario(UsuarioDTO usuario) {
        String sql = "UPDATE usuarios SET nombre=?, apellidos=?, correo=?, rol=?, contrasena=? WHERE usuario=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellidos());
            stmt.setString(3, usuario.getCorreo());
            stmt.setString(4, usuario.getRol());
            stmt.setString(5, usuario.getContrasena());
            stmt.setString(6, usuario.getUsuario());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Usuario actualizado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Usuario no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    // Desactivar usuario (eliminación lógica)
    public boolean desactivarUsuario(String usuario) {
        String sql = "UPDATE usuarios SET activo = false WHERE usuario = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario);
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Usuario desactivado correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Usuario no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al desactivar usuario: " + e.getMessage());
            return false;
        }
    }

    // Cambiar contraseña
    public boolean cambiarContrasena(String usuario, String nuevaContrasena) {
        if (!validarContrasena(nuevaContrasena)) {
            JOptionPane.showMessageDialog(null, "La contraseña debe tener mínimo 8 caracteres.");
            return false;
        }

        String sql = "UPDATE usuarios SET contrasena = ? WHERE usuario = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevaContrasena); // En producción, usar hash
            stmt.setString(2, usuario);
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Contraseña actualizada correctamente.");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Usuario no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cambiar contraseña: " + e.getMessage());
            return false;
        }
    }
}