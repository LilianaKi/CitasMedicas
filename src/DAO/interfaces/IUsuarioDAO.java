/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.UsuarioDTO;
import java.util.List;

/**
 * Interface para operaciones de Usuario
 */
public interface IUsuarioDAO extends IBasicDAO<UsuarioDTO, String> {
    
    /**
     * Busca usuario por nombre de usuario
     */
    UsuarioDTO findByUsuario(String usuario);
    
    /**
     * Valida credenciales de login
     */
    UsuarioDTO validarLogin(String usuario, String contrasena);
    
    /**
     * Verifica si existe un usuario
     */
    boolean existeUsuario(String usuario);
    
    /**
     * Verifica si existe un DNI
     */
    boolean existeDni(String dni);
    
    /**
     * Verifica si existe un correo
     */
    boolean existeCorreo(String correo);
    
    /**
     * Obtiene usuarios activos
     * @return 
     */
    List<UsuarioDTO> findAllActivos();
}
