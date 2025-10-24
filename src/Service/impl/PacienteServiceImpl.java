/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service.impl;

/**
 *
 * @author rogger
 */
import DAO.interfaces.IPacienteDAO;
import MODELO.PacienteDTO;
import Service.interfaces.IPacienteService;
import DataBase.DatabaseUtils;

import java.util.List;

/**
 * Implementación del servicio de Paciente
 * SRP: Solo contiene lógica de negocio
 * DIP: Depende de IPacienteDAO (abstracción), no de implementación
 */
public class PacienteServiceImpl implements IPacienteService {
    
    private final IPacienteDAO pacienteDAO;
    private final DatabaseUtils validator;

    /**
     * Constructor con inyección de dependencias
     * DIP: Recibe abstracción (interface), no implementación concreta
     */
    public PacienteServiceImpl(IPacienteDAO pacienteDAO) {
        this.pacienteDAO = pacienteDAO;
        this.validator = new DatabaseUtils();
    }

    @Override
    public PacienteDTO agregarPaciente(PacienteDTO paciente) {
        // Validar datos del paciente
        validarPaciente(paciente);
        
        // Validar que no exista DNI duplicado
        if (pacienteDAO.existeDni(paciente.getDni(), null)) {
            throw new IllegalArgumentException("El DNI ya está registrado");
        }
        
        // Si no tiene código, generar uno nuevo
        if (paciente.getCodigo() == null || paciente.getCodigo().isEmpty()) {
            paciente.setCodigo(generarNuevoCodigo());
        }
        
        // Guardar paciente
        return pacienteDAO.save(paciente);
    }

    @Override
    public PacienteDTO obtenerPaciente(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        return pacienteDAO.findById(codigo);
    }

    @Override
    public boolean actualizarPaciente(PacienteDTO paciente) {
        // Validar datos del paciente
        validarPaciente(paciente);
        
        // Verificar que el paciente existe
        PacienteDTO existente = pacienteDAO.findById(paciente.getCodigo());
        if (existente == null) {
            throw new IllegalArgumentException("Paciente no encontrado");
        }
        
        // Validar que no exista DNI duplicado (excluyendo el actual)
        if (pacienteDAO.existeDni(paciente.getDni(), paciente.getCodigo())) {
            throw new IllegalArgumentException("El DNI ya está registrado por otro paciente");
        }
        
        // Actualizar paciente
        return pacienteDAO.update(paciente);
    }

    @Override
    public boolean eliminarPaciente(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        
        // Verificar que el paciente existe
        PacienteDTO existente = pacienteDAO.findById(codigo);
        if (existente == null) {
            throw new IllegalArgumentException("Paciente no encontrado");
        }
        
        // Aquí se podría agregar lógica adicional:
        // - Verificar si tiene citas pendientes
        // - Archivar el paciente en lugar de eliminarlo
        // - etc.
        
        return pacienteDAO.delete(codigo);
    }

    @Override
    public List<PacienteDTO> obtenerTodosPacientes() {
        return pacienteDAO.findAll();
    }

    @Override
    public List<PacienteDTO> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return obtenerTodosPacientes();
        }
        return pacienteDAO.findByNombre(nombre);
    }

    @Override
    public PacienteDTO buscarPorDni(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI no puede estar vacío");
        }
        return pacienteDAO.findByDni(dni);
    }

    @Override
    public String generarNuevoCodigo() {
        return pacienteDAO.generarCodigo();
    }

    /**
     * Método privado para validar datos del paciente
     * SRP: Responsabilidad específica de validación
     */
    private void validarPaciente(PacienteDTO paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente no puede ser nulo");
        }

        // Validar campos obligatorios
        if (!validator.validarCampoVacio(paciente.getNombre())) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!validator.validarCampoVacio(paciente.getApellido())) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        if (!validator.validarCampoVacio(paciente.getDni())) {
            throw new IllegalArgumentException("El DNI es obligatorio");
        }

        // Validar formato de nombre y apellido
        if (!validator.validarSoloLetras(paciente.getNombre())) {
            throw new IllegalArgumentException("El nombre solo debe contener letras");
        }
        if (!validator.validarSoloLetras(paciente.getApellido())) {
            throw new IllegalArgumentException("El apellido solo debe contener letras");
        }

        // Validar formato de DNI
        if (!validator.validarDni(paciente.getDni())) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos numéricos");
        }

        // Validar email si está presente
        if (paciente.getGmail() != null && !paciente.getGmail().isEmpty()) {
            if (!validator.validarEmail(paciente.getGmail())) {
                throw new IllegalArgumentException("El formato del email es inválido");
            }
        }

        // Validar teléfono si está presente
        if (paciente.getTelefono() != null && !paciente.getTelefono().isEmpty()) {
            if (!validator.validarTelefono(paciente.getTelefono())) {
                throw new IllegalArgumentException("El teléfono debe tener 9 dígitos numéricos");
            }
        }

        // Validar edad
        if (paciente.getEdad() < 0 || paciente.getEdad() > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120 años");
        }
    }
}