/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO.IMPL;

/**
 *
 * @author rogger
 */
import DAO.interfaces.IPacienteDAO;
import MODELO.PacienteDTO;
import DataBase.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del DAO para Paciente
 * SRP: Solo responsable del acceso a datos
 */
public class PacienteDAOImpl implements IPacienteDAO {

    @Override
    public PacienteDTO save(PacienteDTO paciente) {
        String sql = "INSERT INTO pacientes (codigo, nombre, apellido, dni, gmail, genero, edad, telefono, direccion) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, paciente.getCodigo());
            stmt.setString(2, paciente.getNombre());
            stmt.setString(3, paciente.getApellido());
            stmt.setString(4, paciente.getDni());
            stmt.setString(5, paciente.getGmail());
            stmt.setString(6, paciente.getGenero());
            stmt.setInt(7, paciente.getEdad());
            stmt.setString(8, paciente.getTelefono());
            stmt.setString(9, paciente.getDireccion());
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                return paciente;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar paciente: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public PacienteDTO findById(String codigo) {
        String sql = "SELECT * FROM pacientes WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPaciente(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public boolean update(PacienteDTO paciente) {
        String sql = "UPDATE pacientes SET nombre=?, apellido=?, dni=?, gmail=?, genero=?, " +
                     "edad=?, telefono=?, direccion=? WHERE codigo=?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, paciente.getNombre());
            stmt.setString(2, paciente.getApellido());
            stmt.setString(3, paciente.getDni());
            stmt.setString(4, paciente.getGmail());
            stmt.setString(5, paciente.getGenero());
            stmt.setInt(6, paciente.getEdad());
            stmt.setString(7, paciente.getTelefono());
            stmt.setString(8, paciente.getDireccion());
            stmt.setString(9, paciente.getCodigo());
            
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(String codigo) {
        String sql = "DELETE FROM pacientes WHERE codigo = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PacienteDTO> findAll() {
        List<PacienteDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM pacientes ORDER BY codigo";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                lista.add(mapResultSetToPaciente(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener pacientes: " + e.getMessage(), e);
        }
        
        return lista;
    }

    @Override
    public List<PacienteDTO> findByNombre(String nombre) {
        List<PacienteDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM pacientes WHERE nombre LIKE ? OR apellido LIKE ? ORDER BY nombre, apellido";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String busqueda = "%" + nombre + "%";
            stmt.setString(1, busqueda);
            stmt.setString(2, busqueda);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                lista.add(mapResultSetToPaciente(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en búsqueda: " + e.getMessage(), e);
        }
        
        return lista;
    }

    @Override
    public PacienteDTO findByDni(String dni) {
        String sql = "SELECT * FROM pacientes WHERE dni = ?";
        
        try (Connection conn = DatabaseConnection.ensureConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dni);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPaciente(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por DNI: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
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
            throw new RuntimeException("Error al verificar DNI: " + e.getMessage(), e);
        }
        
        return false;
    }

    @Override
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
            throw new RuntimeException("Error al generar código: " + e.getMessage(), e);
        }
    }

    /**
     * Método auxiliar para mapear ResultSet a Paciente
     * SRP: Responsabilidad específica de mapeo
     */
    private PacienteDTO mapResultSetToPaciente(ResultSet rs) throws SQLException {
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
}