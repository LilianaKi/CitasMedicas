/**
 *
 * @author misae
 */

package MODELO;
public class PacienteDTO {
    private String codigo;
    private String nombre;
    private String apellido;
    private String dni;
    private String gmail;
    private String genero;
    private int edad;
    private String telefono;
    private String direccion;

    public PacienteDTO(String codigo, String nombre, String apellido, String dni, String gmail, String genero, int edad, String telefono, String direccion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.gmail = gmail;
        this.genero = genero;
        this.edad = edad;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    // Getters y setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getGmail() { return gmail; }
    public void setGmail(String gmail) { this.gmail = gmail; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    @Override
    public String toString() {
        // Para guardar en txt separado por comas
        return codigo + "," + nombre + "," + apellido + "," + dni + "," + gmail + "," + genero + "," + edad + "," + telefono + "," + direccion;
    }
}
