package MODELO;

import java.util.Date;

public class CitaMedicaDTO {
    private String codigo;
    private String paciente;
    private String especialidad;
    private String doctor;
    private Date fecha;
    private String hora;
    private String motivo;
    private String estado;  // Nuevo atributo para estado

    // Constructor completo con estado
    public CitaMedicaDTO(String codigo, String paciente, String especialidad, String doctor,
                      Date fecha, String hora, String motivo, String estado) {
        this.codigo = codigo;
        this.paciente = paciente;
        this.especialidad = especialidad;
        this.doctor = doctor;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    // Constructor sin estado, asigna "Pendiente" por defecto
    public CitaMedicaDTO(String codigo, String paciente, String especialidad, String doctor,
                      Date fecha, String hora, String motivo) {
        this(codigo, paciente, especialidad, doctor, fecha, hora, motivo, "Pendiente");
    }

    // Getters y setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getPaciente() { return paciente; }
    public void setPaciente(String paciente) { this.paciente = paciente; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getDoctor() { return doctor; }
    public void setDoctor(String doctor) { this.doctor = doctor; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        // Formato para guardar en archivo: codigo|paciente|especialidad|doctor|fecha(ms)|hora|motivo|estado
        return codigo + "|" + paciente + "|" + especialidad + "|" + doctor + "|" +
               fecha.getTime() + "|" + hora + "|" + motivo + "|" + estado;
    }
}
