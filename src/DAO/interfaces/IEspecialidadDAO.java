/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.EspecialidadDTO;

/**
 * Interface para operaciones de Especialidad
 */
public interface IEspecialidadDAO extends IBasicDAO<EspecialidadDTO, String> {
    
    /**
     * Verifica si existe una especialidad por nombre
     */
    boolean existeEspecialidad(String nombre);
    
    /**
     * Genera el siguiente código automático
     */
    String generarCodigo();
    
    /**
     * Verifica si tiene doctores asociados
     */
    boolean tieneDoctoresAsociados(String codigo);
}
