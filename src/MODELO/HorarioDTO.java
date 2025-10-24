/**
 *
 * @author Misael RC
 */
package MODELO;

import java.util.Date;

public class HorarioDTO {
    private String codigo;      // Código automático, ej: H001
    private String doctor;      // Nombre completo del doctor
    private Date dia;           // Fecha (usando java.util.Date)
    private String horaInicio;  // Hora inicio en formato HH:mm
    private String horaFin;     // Hora fin en formato HH:mm

    public HorarioDTO(String codigo, String doctor, Date dia, String horaInicio, String horaFin) {
        this.codigo = codigo;
        this.doctor = doctor;
        this.dia = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    // Getters y setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getDoctor() { return doctor; }
    public void setDoctor(String doctor) { this.doctor = doctor; }

    public Date getDia() { return dia; }
    public void setDia(Date dia) { this.dia = dia; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    @Override
    public String toString() {
        // Guardar en txt separado por |
        return codigo + "|" + doctor + "|" + dia.getTime() + "|" + horaInicio + "|" + horaFin;
    }
}
