/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Service.interfaces;

/**
 *
 * @author rogger
 */
import MODELO.PacienteDTO;
import java.util.List;

/**
 * Interface del servicio de Paciente
 * Define las operaciones de lógica de negocio
 */
public interface IPacienteService {
    PacienteDTO agregarPaciente(PacienteDTO paciente);
    PacienteDTO obtenerPaciente(String codigo);
    boolean actualizarPaciente(PacienteDTO paciente);
    boolean eliminarPaciente(String codigo);
    List<PacienteDTO> obtenerTodosPacientes();
    List<PacienteDTO> buscarPorNombre(String nombre);
    PacienteDTO buscarPorDni(String dni);
    String generarNuevoCodigo();
}