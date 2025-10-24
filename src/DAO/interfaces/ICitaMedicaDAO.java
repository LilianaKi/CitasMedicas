/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.CitaMedicaDTO;
import java.util.Date;
import java.util.List;

/**
 * Interface para operaciones de Cita Médica
 */
public interface ICitaMedicaDAO extends IBasicDAO<CitaMedicaDTO, String> {
    
    /**
     * Busca citas por estado
     */
    List<CitaMedicaDTO> findByEstado(String estado);
    
    /**
     * Busca citas por fecha
     */
    List<CitaMedicaDTO> findByFecha(Date fecha);
    
    /**
     * Busca citas por paciente
     */
    List<CitaMedicaDTO> findByPaciente(String codigoPaciente);
    
    /**
     * Busca citas por doctor
     */
    List<CitaMedicaDTO> findByDoctor(String codigoDoctor);
    
    /**
     * Genera el siguiente código automático
     */
    String generarCodigo();
    
    /**
     * Cambia el estado de una cita
     */
    boolean cambiarEstado(String codigo, String nuevoEstado);
}
