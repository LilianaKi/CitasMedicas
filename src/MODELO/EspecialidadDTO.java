/**
 *
 * @author Misael RC
 */
package MODELO;
public class EspecialidadDTO {
    private String codigo;
    private String nombre;

    public EspecialidadDTO(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    // Getters y setters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
