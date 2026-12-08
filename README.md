# BosqueFarma

**Español** | [English](README.en.md)

Aplicación de escritorio en **Java Swing** para la gestión de una farmacia: funcionarios, inventario de medicamentos, turnos de atención, órdenes de pacientes y reportes.

Nació como proyecto académico y se está refactorizando por ciclos (ver [Roadmap](#roadmap)) para llevarlo a un código limpio, probado y documentado.

[![CI](https://github.com/Kesagaro/ProyectoMeditech/actions/workflows/ci.yml/badge.svg)](https://github.com/Kesagaro/ProyectoMeditech/actions/workflows/ci.yml) ![Java](https://img.shields.io/badge/Java-17%2B-orange) ![Maven](https://img.shields.io/badge/build-Maven-C71A36) ![Swing](https://img.shields.io/badge/UI-Swing-blue) ![Arquitectura](https://img.shields.io/badge/arquitectura-MVC-green)

## Descargar y probar

1. Instalar **Java 17 o superior** (por ejemplo [Temurin](https://adoptium.net/)).
2. Descargar [**BosqueFarma.jar**](https://github.com/Kesagaro/ProyectoMeditech/releases/latest/download/BosqueFarma.jar) desde la [última release](https://github.com/Kesagaro/ProyectoMeditech/releases/latest).
3. Abrirlo con doble clic o con `java -jar BosqueFarma.jar`.

La primera vez, crea la cuenta del administrador con **Crear cuenta de administrador**; después, el administrador registra a los demás funcionarios desde **Funcionarios**. Los datos se guardan en la carpeta `data/` junto al `.jar`.

## Funcionalidades

- Inicio de sesión con roles: el **administrador** registra y elimina cuentas (nunca la suya); el **funcionario** usa el resto de la aplicación. El menú muestra quién inició sesión y con qué rol
- Inventario en una tabla ordenable: agregar, actualizar y eliminar medicamentos; al elegir una fila sus datos pasan al formulario para editarlos
- Búsqueda de medicamentos por nombre con precio y stock
- Turnos de atención asociados a la cédula del paciente; la numeración se conserva al cerrar la aplicación y vuelve a 1 cada día
- Órdenes de pacientes que validan el medicamento y el stock disponible, lo descuentan del inventario y registran fecha y total en pesos
- Tabla de funcionarios con su rol (sin contraseñas); se elimina el que se elija en la tabla
- Reportes: Top 5 de medicamentos más expendidos, calculado con las órdenes registradas

## Capturas

| Inicio | Menú principal |
|---|---|
| ![Pantalla de inicio](docs/img/01-inicio.png) | ![Menú principal](docs/img/03-menu.png) |
| **Inventario** | **Búsqueda de medicamentos** |
| ![Inventario de medicamentos](docs/img/04-inventario.png) | ![Búsqueda de medicamentos por nombre](docs/img/05-busqueda.png) |
| **Órdenes de pacientes** | **Top ventas** |
| ![Registro y listado de órdenes](docs/img/06-ordenes.png) | ![Top 5 de medicamentos más expendidos](docs/img/07-top-ventas.png) |
| **Turnos** | **Funcionarios** |
| ![Turno asignado a un paciente](docs/img/08-turno.png) | ![Listado de funcionarios sin contraseñas](docs/img/09-funcionarios.png) |

Capturas tomadas de la aplicación con datos de ejemplo.

## Tecnologías

- Java 17+ (probado con JDK 17, 21 y 25)
- Swing con [FlatLaf](https://www.formdev.com/flatlaf/) (apariencia moderna), tablas ordenables y un tema propio de colores y fuentes (`Tema`)
- SQLite con JDBC (base incrustada en un archivo, sin servidor que instalar)
- Maven (con Maven Wrapper) y JUnit 5
- GitHub Actions: compila y ejecuta las pruebas en cada push y pull request

## Ejecutar en VS Code

1. Instalar un **JDK 17 o superior** (por ejemplo [Temurin](https://adoptium.net/)).
2. Abrir la carpeta del proyecto en VS Code.
3. Instalar la extensión recomendada **Extension Pack for Java** (VS Code la sugiere al abrir el proyecto).
4. Pulsar **F5** y elegir **Ejecutar BosqueFarma**.

Usuario de demostración (administrador): cédula `112233`, contraseña `112233`.

### Desde la terminal

Desde la raíz del proyecto (los datos se guardan en `data/`, relativo a esa carpeta). No hace falta instalar Maven: `mvnw` lo descarga la primera vez (en Windows, `mvnw.cmd`).

```bash
./mvnw compile exec:java
```

Para generar el ejecutable en `target/BosqueFarma.jar`:

```bash
./mvnw package
```

Al subir un tag con la versión de `pom.xml` (por ejemplo `v1.0.0`), GitHub Actions publica ese `.jar` en Releases.

## Pruebas

Las pruebas JUnit 5 están en `src/test/java` y cubren los turnos, las reglas de órdenes, stock y Top 5, los permisos por rol, y la persistencia de funcionarios (hash de contraseñas), medicamentos, órdenes (venta y descuento de stock en una transacción) y la importación de los archivos de versiones anteriores. Cada prueba usa una base en una carpeta temporal, sin tocar `data/`.

```bash
./mvnw test
```

En VS Code también aparecen en la vista **Testing** (ícono del matraz). GitHub Actions las ejecuta con Java 17 y 21 en cada push y pull request.

## Arquitectura (MVC)

```
src/main/java/co/edu/unbosque/
├── controller/          Main (punto de entrada) y Controller (eventos vista → modelo)
├── model/               Farmacia (fachada y reglas de negocio), Resultado y Turnos
│   └── persistence/     BaseDeDatos (SQLite), DAO y DTO de funcionarios, medicamentos, órdenes y turnos; importación de archivos antiguos
└── view/                View (JFrame + CardLayout), un panel por pantalla, Tema (FlatLaf, colores y fuentes) y Tabla

src/main/resources/            Logo de la aplicación
src/test/java/co/edu/unbosque/ Pruebas JUnit del modelo y la persistencia
```

### Diagrama de clases

![Diagrama de clases MVC](docs/diagramas/diagrama-de-clases.png)

Modelo editable en Astah: [`docs/diagramas/BosqueFarma.asta`](docs/diagramas/BosqueFarma.asta).

### Persistencia

Los datos se guardan en una base **SQLite** en `data/bosquefarma.db`. SQLite va incluido en el `.jar` como librería: no hay que instalar ni configurar ningún servidor. Todas las consultas usan `PreparedStatement`, y registrar una orden descuenta el stock en la misma transacción.

| Tabla | Columnas | Contenido |
|---|---|---|
| `funcionarios` | `cedula`, `password`, `nombre`, `correo`, `rol` | Funcionarios; la contraseña se guarda como hash PBKDF2 con sal y el rol es `ADMINISTRADOR` o `FUNCIONARIO` |
| `medicamentos` | `id`, `nombre`, `empresa`, `precio`, `cantidad` | Inventario (el stock no puede quedar negativo) |
| `ordenes` | `id`, `documento`, `entidad`, `medicamento`, `cantidad`, `fecha`, `total` | Órdenes; las importadas de versiones antiguas no tienen fecha ni total |
| `turnos` | `dia`, `siguiente` | Turno siguiente del día |

**Actualizar desde la versión 1.1.0 o anterior:** al crear la base por primera vez, la aplicación importa los archivos que usaban esas versiones (`usuarios.txt`, `Medicamentos.txt`, `ordenes.txt` y `turnos.txt`) y los deja sin cambios como respaldo. Así se carga también el usuario de demostración de `data/usuarios.txt`.

**Actualizar desde la versión 1.3.0 o anterior:** la base existente recibe la columna `rol` y la primera cuenta registrada pasa a ser la del administrador.

## Roadmap

- [x] **Ciclo 1: Bugs críticos.** Listeners duplicados, turnos desde 1, actualizar por ID real, validación de entradas, cédulas únicas.
- [x] **Ciclo 2: Funciones incompletas.** Listar y eliminar inventario, guardar nombre y correo en el registro, cédula en turnos, botón "Medicina".
- [x] **Ciclo 3: Lógica de negocio.** Las órdenes validan y descuentan stock; Top 5 calculado con datos reales.
- [x] **Ciclo 4: Limpieza.** Nombres claros, código muerto fuera, recursos cargados con `getResource()`.
- [x] **Ciclo 5: Seguridad y datos.** Contraseñas con hash y sal; CSV robusto.
- [x] **Ciclo 6: Pruebas.** JUnit para DAO, turnos y reglas de negocio.

### Fase 2

- [x] **Ciclo 7: Maven y CI.** Estructura estándar de Maven, Maven Wrapper y GitHub Actions.
- [x] **Ciclo 8: Release ejecutable.** `BosqueFarma.jar` publicado en GitHub Releases.
- [x] **Ciclo 9: Reglas en el modelo.** Validaciones del controlador movidas al modelo, con pruebas.
- [x] **Ciclo 10: Mejoras funcionales.** Órdenes con fecha y total, turnos persistentes, sesión del funcionario.
- [x] **Ciclo 11: Presentación.** README en inglés y metadatos del repositorio.
- [x] **Ciclo 12: Base de datos.** Persistencia en SQLite con JDBC.

### Fase 3

- [x] **Ciclo 13: Interfaz moderna.** FlatLaf, tablas ordenables en inventario, órdenes, funcionarios, búsqueda y Top 5, y un diseño común para todas las pantallas.

### Fase 4

- [x] **Ciclo 14: Roles y permisos.** Administrador y funcionario; solo el administrador gestiona cuentas y nadie elimina la suya.
- [ ] **Ciclo 15: Stock bajo y vencimientos.**
- [ ] **Ciclo 16: Reportes.** Filtros por fecha, exportar a CSV y gráfico del Top 5.
- [ ] **Ciclo 17: Instalador sin Java** con `jpackage`.

## Documentación

- [`docs/`](docs/README.md): diagramas UML (Astah) y decisiones de diseño.
