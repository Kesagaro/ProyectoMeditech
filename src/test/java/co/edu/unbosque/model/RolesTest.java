package co.edu.unbosque.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import co.edu.unbosque.model.persistence.BaseDeDatos;

/** Quién puede registrar y eliminar cuentas. */
class RolesTest {

    @TempDir
    File datos;

    private Farmacia farmacia;

    @BeforeEach
    void preparar() {
        farmacia = new Farmacia(datos);
    }

    private List<String> funcionarios() {
        return farmacia.filasFuncionarios().stream().map(Arrays::toString).toList();
    }

    @Test
    void laPrimeraCuentaEsDeAdministradorYSeCreaSinSesion() {
        assertFalse(farmacia.hayFuncionarios());
        assertTrue(farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co").exito());
        assertTrue(farmacia.hayFuncionarios());
        assertEquals(List.of("[1, Admin, a@x.co, Administrador]"), funcionarios());
    }

    @Test
    void sinSesionNoSePuedenRegistrarMasCuentas() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        assertEquals(new Resultado(false, "Solo un administrador puede registrar funcionarios."),
                farmacia.registrarFuncionario("2", "b", "Intruso", "b@x.co"));
        assertEquals(1, funcionarios().size());
    }

    @Test
    void elAdministradorRegistraFuncionariosYAdministradores() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        farmacia.iniciarSesion("1", "a");
        assertTrue(farmacia.esAdministrador());
        assertTrue(farmacia.registrarFuncionario("2", "b", "Bea", "b@x.co").exito());
        assertTrue(farmacia.registrarFuncionario("3", "c", "Carlos", "c@x.co", true).exito());
        assertEquals(List.of("[1, Admin, a@x.co, Administrador]", "[2, Bea, b@x.co, Funcionario]",
                "[3, Carlos, c@x.co, Administrador]"), funcionarios());
    }

    @Test
    void unFuncionarioNoGestionaCuentas() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        farmacia.iniciarSesion("1", "a");
        farmacia.registrarFuncionario("2", "b", "Bea", "b@x.co");
        farmacia.cerrarSesion();

        farmacia.iniciarSesion("2", "b");
        assertFalse(farmacia.esAdministrador());
        assertEquals(new Resultado(false, "Solo un administrador puede registrar funcionarios."),
                farmacia.registrarFuncionario("3", "c", "Carlos", "c@x.co", true));
        assertEquals("Solo un administrador puede eliminar funcionarios.", farmacia.eliminarUsuarioPorCedula("1"));
        assertEquals(2, funcionarios().size());
    }

    @Test
    void nadiePuedeEliminarSuPropiaCuenta() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        farmacia.iniciarSesion("1", "a");
        farmacia.registrarFuncionario("2", "b", "Bea", "b@x.co");

        assertEquals("No puede eliminar su propia cuenta.", farmacia.eliminarUsuarioPorCedula(" 1 "));
        assertEquals("Usuario eliminado con éxito.", farmacia.eliminarUsuarioPorCedula("2"));
        assertEquals(List.of("[1, Admin, a@x.co, Administrador]"), funcionarios(),
                "siempre queda al menos un administrador");
    }

    @Test
    void alCerrarSesionSePierdenLosPermisos() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        farmacia.iniciarSesion("1", "a");
        farmacia.cerrarSesion();
        assertFalse(farmacia.esAdministrador());
        assertEquals("Solo un administrador puede eliminar funcionarios.", farmacia.eliminarUsuarioPorCedula("1"));
    }

    @Test
    void unaContrasenaIncorrectaNoAbreSesion() {
        farmacia.registrarFuncionario("1", "a", "Admin", "a@x.co");
        farmacia.iniciarSesion("1", "mala");
        assertFalse(farmacia.esAdministrador());
    }

    @Test
    void unaBaseDeLaVersionAnteriorRecibeElRolYSuPrimeraCuentaEsAdministrador(@TempDir File antigua) throws Exception {
        // esquema de funcionarios de la versión 1.3.0, sin columna rol
        try (Connection conexion = DriverManager.getConnection(
                "jdbc:sqlite:" + new File(antigua, BaseDeDatos.ARCHIVO).getAbsolutePath());
                Statement sql = conexion.createStatement()) {
            sql.execute("CREATE TABLE funcionarios (cedula TEXT PRIMARY KEY, password TEXT NOT NULL, nombre TEXT, correo TEXT)");
            sql.execute("INSERT INTO funcionarios VALUES ('10', 'x', 'Primera', 'p@x.co'), ('20', 'y', 'Segunda', 's@x.co')");
        }
        Farmacia actualizada = new Farmacia(antigua);
        assertEquals(List.of("[10, Primera, p@x.co, Administrador]", "[20, Segunda, s@x.co, Funcionario]"),
                actualizada.filasFuncionarios().stream().map(Arrays::toString).toList());
        new Farmacia(antigua); // reabrir no vuelve a cambiar nada
        assertEquals(2, actualizada.filasFuncionarios().size());
    }
}
