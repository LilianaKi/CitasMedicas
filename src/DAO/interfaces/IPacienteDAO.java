/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.PacienteDTO;
import java.util.List;

/**
 * Interface específica para operaciones de Paciente
 * Extiende operaciones básicas y agrega búsquedas específicas
 */
public interface IPacienteDAO extends IBasicDAO<PacienteDTO, String> {
    
    /**
     * Busca pacientes por nombre o apellido
     */
    List<PacienteDTO> findByNombre(String nombre);
    
    /**
     * Busca paciente por DNI
     */
    PacienteDTO findByDni(String dni);
    
    /**
     * Verifica si existe un DNI (para validación de duplicados)
     */
    boolean existeDni(String dni, String codigoExcluir);
    
    /**
     * Genera el siguiente código automático
     */
    String generarCodigo();
}