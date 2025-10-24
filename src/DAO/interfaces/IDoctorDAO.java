/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.clsDoctorDTO;
import java.util.List;

/**
 * Interface para operaciones de Doctor
 */
public interface IDoctorDAO extends IBasicDAO<clsDoctorDTO, String> {
    
    /**
     * Busca doctores por apellido
     */
    List<clsDoctorDTO> findByApellido(String apellido);
    
    /**
     * Busca doctores por especialidad
     */
    List<clsDoctorDTO> findByEspecialidad(String especialidad);
    
    /**
     * Genera el siguiente código automático
     */
    String generarCodigo();
    
    /**
     * Verifica si tiene citas asociadas
     */
    boolean tieneCitasAsociadas(String codigo);
}