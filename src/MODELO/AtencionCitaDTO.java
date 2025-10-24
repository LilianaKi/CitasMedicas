package MODELO;

import java.util.Date;

public class AtencionCitaDTO {
    private String codigoCita;      // Código de la cita atendida
    private String diagnostico;
    private String tratamiento;
    private String observacion;
    private String estado;          
    private Date fechaAtencion;

    public AtencionCitaDTO() {
        // Constructor vacío
    }

    public AtencionCitaDTO(String codigoCita, String diagnostico, String tratamiento, String observacion, String estado, Date fechaAtencion) {
        this.codigoCita = codigoCita;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observacion = observacion;
        this.estado = estado;
        this.fechaAtencion = fechaAtencion;
    }

    // Getters y setters
    public String getCodigoCita() {  
        return codigoCita;
    }

    public void setCodigoCita(String codigoCita) {
        this.codigoCita = codigoCita;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaAtencion() {
        return fechaAtencion;
    }

    public void setFechaAtencion(Date fechaAtencion) {
        this.fechaAtencion = fechaAtencion;
    }

    @Override
    public String toString() {
        // Formato para guardar en archivo: campos separados por '|', fecha en milisegundos
        return codigoCita + "|" + diagnostico + "|" + tratamiento + "|" + observacion + "|" + estado + "|" + (fechaAtencion != null ? fechaAtencion.getTime() : "");
    }
}
