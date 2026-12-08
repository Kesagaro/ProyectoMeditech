package co.edu.unbosque.model.persistence;

/** Permisos de un funcionario: solo el administrador gestiona las cuentas. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    FUNCIONARIO("Funcionario");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    /** Nombre para mostrar en pantalla. */
    @Override
    public String toString() {
        return nombre;
    }
}
