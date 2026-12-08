package co.edu.unbosque.model.persistence;

public class FuncionarioDTO {
    private String cedula;
    private String password;
    private String nombre;
    private String correo;
    private Rol rol;

    /** Funcionario con rol {@link Rol#FUNCIONARIO}. */
    public FuncionarioDTO(String cedula, String password, String nombre, String correo) {
        this(cedula, password, nombre, correo, Rol.FUNCIONARIO);
    }

    public FuncionarioDTO(String cedula, String password, String nombre, String correo, Rol rol) {
        this.cedula = cedula;
        this.password = password;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }


    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        // sin la contraseña: este texto puede terminar en registros o en pantalla
        return "FuncionarioDTO[cedula=" + cedula + ", nombre=" + nombre + ", correo=" + correo + ", rol=" + rol.name() + "]";
    }
}