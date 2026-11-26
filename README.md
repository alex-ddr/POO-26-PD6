# PD5 - CRUD Completo + Excepciones + MVC + BD (Sistema FILEY)

LINK OF THE VIDEO : https://youtu.be/J1F46C0Bk8E

## 1. Documentación de lo Implementado

En esta práctica se extendió el sistema FILEY (iniciado en PD2 y conectado a BD en PD4)
para implementar **CRUD completo** sobre las tres entidades, **excepciones personalizadas**,
**DAOs separados por entidad** y una demostración integral desde `main()`.

### Estructura de paquetes

```
src/
├── MainFILEY.java           ← Punto de entrada (MVC + demo CRUD)
├── datos/                   ← Entidades del dominio
│   ├── Stand.java
│   ├── Editorial.java
│   ├── Reserva.java
│   └── EstadoStand.java     ← enum
├── excepciones/             ← Excepciones personalizadas del sistema
│   ├── FileyException.java
│   ├── ConexionException.java
│   ├── StandNoEncontradoException.java
│   ├── EditorialNoEncontradaException.java
│   ├── ReservaNoEncontradaException.java
│   └── StandOcupadoException.java
├── bd/                      ← Capa de Base de Datos
│   ├── ConexionBD.java      ← SOLO gestión de la conexión
│   ├── StandDAO.java        ← CRUD de stands
│   ├── EditorialDAO.java    ← CRUD de editoriales
│   ├── ReservaDAO.java      ← CRUD de reservaciones
│   └── FileyDAO.java        ← (legado - solo lecturas PD4)
└── mvc/                     ← Patrón MVC
    ├── FileyModelo.java
    ├── FileyVista.java
    └── FileyControlador.java
```

### Capas implementadas

| Capa | Clases | Responsabilidad |
|------|--------|-----------------|
| **Datos** | `Stand`, `Editorial`, `Reserva`, `EstadoStand` | Representación de entidades del dominio |
| **BD - Conexión** | `ConexionBD` | Abrir/verificar conexión JDBC. No hace CRUD. |
| **BD - DAO** | `StandDAO`, `EditorialDAO`, `ReservaDAO` | CRUD completo por entidad usando `PreparedStatement` y `ResultSet` |
| **MVC - Modelo** | `FileyModelo` | Orquesta los 3 DAO. El Controlador sólo habla con él. |
| **MVC - Vista** | `FileyVista` | Imprime en consola. No conoce SQL ni lógica de negocio. |
| **MVC - Controlador** | `FileyControlador` | Coordina el flujo: pide datos al Modelo y los pasa a la Vista. |
| **Excepciones** | `excepciones.*` | Excepciones tipadas por entidad y situación. |

---

## 2. Diagrama Entidad-Relación (E-R)

```mermaid
erDiagram
    STANDS ||--o{ RESERVACIONES : "es reservado en"
    EDITORIALES ||--o{ RESERVACIONES : "realiza"

    STANDS {
        int id PK
        varchar nombre
        double metros_cuadrados
        double precio_metro_cuadrado
        estado_stand estado
    }

    EDITORIALES {
        int id PK
        varchar nombre
        varchar correo_contacto
    }

    RESERVACIONES {
        int id PK
        int stand_id FK
        int editorial_id FK
        date fecha_reserva
        double costo_total_acordado
        double monto_pagado
        boolean descuento_pronto_pago
    }
```

---

## 3. Diagrama de Clases UML (MVC + Capa de BD + Excepciones)

```mermaid
classDiagram
    direction TB

    class MainFILEY {
        +main(String[] args) void
    }

    class FileyControlador {
        -FileyModelo modelo
        -FileyVista vista
        +ejecutarDemoCompleto() void
        +demoCRUDStands() void
        +demoCRUDEditoriales() void
        +demoCRUDReservas() void
    }

    class FileyVista {
        +mostrarEstadoConexion(boolean) void
        +mostrarListaStands(List~Stand~) void
        +mostrarListaEditoriales(List~Editorial~) void
        +mostrarListaReservaciones(List~Reserva~) void
        +mostrarSeccion(String) void
        +mostrarMensaje(String) void
        +mostrarError(String) void
    }

    class FileyModelo {
        -StandDAO standDAO
        -EditorialDAO editorialDAO
        -ReservaDAO reservaDAO
        +verificarConexionBD() boolean
        +obtenerStands() List~Stand~
        +crearStand(Stand) int
        +actualizarStand(Stand) void
        +eliminarStand(int) void
        +obtenerEditoriales() List~Editorial~
        +crearEditorial(Editorial) int
        +actualizarEditorial(Editorial) void
        +eliminarEditorial(int) void
        +obtenerReservaciones() List~Reserva~
        +crearReserva(Reserva) int
        +actualizarReserva(Reserva) void
        +eliminarReserva(int) void
    }

    class ConexionBD {
        +obtenerConexion() Connection$
        +probarConexion() boolean$
    }

    class StandDAO {
        +insertar(Stand) int
        +leerTodos() List~Stand~
        +buscarPorId(int) Stand
        +actualizar(Stand) void
        +eliminar(int) void
        -mapear(ResultSet) Stand
    }

    class EditorialDAO {
        +insertar(Editorial) int
        +leerTodas() List~Editorial~
        +buscarPorId(int) Editorial
        +actualizar(Editorial) void
        +eliminar(int) void
        -mapear(ResultSet) Editorial
    }

    class ReservaDAO {
        +insertar(Reserva) int
        +leerTodas() List~Reserva~
        +buscarPorId(int) Reserva
        +actualizar(Reserva) void
        +eliminar(int) void
        -mapear(ResultSet) Reserva
    }

    class Stand {
        -int id
        -String nombre
        -double metrosCuadrados
        -double precioPorMetroCuadrado
        -EstadoStand estado
        +calcularPrecioTotal() double
    }

    class Editorial {
        -int id
        -String nombre
        -String correoContacto
    }

    class Reserva {
        -int id
        -Stand stand
        -Editorial editorial
        -LocalDate fechaReserva
        -double costoTotalAcordado
        -double montoPagado
        -boolean descuentoProntoPagoAplicado
    }

    class EstadoStand {
        <<enumeration>>
        DISPONIBLE
        RESERVADO
        OCUPADO
        BLOQUEADO
    }

    class FileyException {
        +FileyException(String mensaje)
        +FileyException(String mensaje, Throwable causa)
    }

    class ConexionException {
        +ConexionException(String mensaje)
        +ConexionException(String mensaje, Throwable causa)
    }

    class StandNoEncontradoException {
        -int idStand
        +StandNoEncontradoException(int idStand)
        +getIdStand() int
    }

    class EditorialNoEncontradaException {
        -int idEditorial
        +EditorialNoEncontradaException(int idEditorial)
        +getIdEditorial() int
    }

    class ReservaNoEncontradaException {
        -int idReserva
        +ReservaNoEncontradaException(int idReserva)
        +getIdReserva() int
    }

    class StandOcupadoException {
        -int idStand
        -String estadoActual
        +StandOcupadoException(int idStand, String estadoActual)
        +getIdStand() int
        +getEstadoActual() String
    }

    MainFILEY ..> FileyControlador
    MainFILEY ..> FileyModelo
    MainFILEY ..> FileyVista
    MainFILEY ..> StandDAO
    MainFILEY ..> EditorialDAO
    MainFILEY ..> ReservaDAO

    FileyControlador --> FileyModelo
    FileyControlador --> FileyVista
    FileyModelo --> StandDAO
    FileyModelo --> EditorialDAO
    FileyModelo --> ReservaDAO
    FileyModelo ..> ConexionBD

    StandDAO ..> ConexionBD
    EditorialDAO ..> ConexionBD
    ReservaDAO ..> ConexionBD

    StandDAO ..> Stand
    EditorialDAO ..> Editorial
    ReservaDAO ..> Reserva
    ReservaDAO ..> Stand
    ReservaDAO ..> Editorial

    Reserva --> Stand
    Reserva --> Editorial
    Stand --> EstadoStand

    FileyException <|-- ConexionException
    FileyException <|-- StandNoEncontradoException
    FileyException <|-- EditorialNoEncontradaException
    FileyException <|-- ReservaNoEncontradaException
    FileyException <|-- StandOcupadoException

    StandDAO ..> ConexionException
    StandDAO ..> StandNoEncontradoException
    EditorialDAO ..> ConexionException
    EditorialDAO ..> EditorialNoEncontradaException
    ReservaDAO ..> ConexionException
    ReservaDAO ..> StandOcupadoException
    ReservaDAO ..> ReservaNoEncontradaException
    ConexionBD ..> ConexionException
```

---

## 4. CRUD por Entidad — Estrategia de División

La estrategia central es **un DAO por entidad**, donde cada DAO encapsula
la **totalidad** de las operaciones CRUD de su tabla.
`ConexionBD` es una clase aparte que solo gestiona la conexión.

### STANDS (`StandDAO`)

| Operación | Método | SQL |
|-----------|--------|-----|
| **C**reate | `insertar(Stand)` | `INSERT INTO stands ... RETURNING id` |
| **R**ead all | `leerTodos()` | `SELECT * FROM stands ORDER BY id` |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM stands WHERE id = ?` |
| **U**pdate | `actualizar(Stand)` | `UPDATE stands SET ... WHERE id = ?` |
| **D**elete | `eliminar(int)` | `DELETE FROM stands WHERE id = ?` |

### EDITORIALES (`EditorialDAO`)

| Operación | Método | SQL |
|-----------|--------|-----|
| **C**reate | `insertar(Editorial)` | `INSERT INTO editoriales ... RETURNING id` |
| **R**ead all | `leerTodas()` | `SELECT * FROM editoriales ORDER BY id` |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM editoriales WHERE id = ?` |
| **U**pdate | `actualizar(Editorial)` | `UPDATE editoriales SET ... WHERE id = ?` |
| **D**elete | `eliminar(int)` | `DELETE FROM editoriales WHERE id = ?` |

### RESERVACIONES (`ReservaDAO`)

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Reserva)` | `INSERT INTO reservaciones ... RETURNING id` | Verifica estado del stand; usa **transacción** para insertar y cambiar estado del stand a `RESERVADO` |
| **R**ead all | `leerTodas()` | `SELECT ... INNER JOIN stands INNER JOIN editoriales` | Reconstruye objetos completos con JOIN |
| **R**ead one | `buscarPorId(int)` | `SELECT ... INNER JOIN ... WHERE r.id = ?` | |
| **U**pdate | `actualizar(Reserva)` | `UPDATE reservaciones SET ... WHERE id = ?` | Actualiza montos y descuento |
| **D**elete | `eliminar(int)` | `DELETE FROM reservaciones WHERE id = ?` | Usa **transacción** para borrar y liberar el stand a `DISPONIBLE` |

---

## 5. Excepciones del Paquete `excepciones`

Todas las excepciones son **no chequeadas** (`RuntimeException`) para evitar
que SQL se filtre hacia las capas superiores del MVC.

| Clase | Dónde se lanza | Argumento(s) clave |
|-------|---------------|--------------------|
| `FileyException` | Clase base. No se lanza directamente. | `String mensaje`, `Throwable causa` |
| `ConexionException` | `ConexionBD.obtenerConexion()`, cualquier bloque `catch (SQLException)` en los DAO | `String mensaje` + causa original |
| `StandNoEncontradoException` | `StandDAO.buscarPorId()`, `StandDAO.actualizar()`, `StandDAO.eliminar()` cuando 0 filas afectadas | `int idStand` |
| `EditorialNoEncontradaException` | `EditorialDAO.buscarPorId()`, `EditorialDAO.actualizar()`, `EditorialDAO.eliminar()` cuando 0 filas afectadas | `int idEditorial` |
| `ReservaNoEncontradaException` | `ReservaDAO.buscarPorId()`, `ReservaDAO.actualizar()`, `ReservaDAO.eliminar()` cuando 0 filas afectadas | `int idReserva` |
| `StandOcupadoException` | `ReservaDAO.insertar()` cuando el stand consultado no está en estado `DISPONIBLE` | `int idStand`, `String estadoActual` |

**Jerarquía:**
```
RuntimeException
    └── FileyException
            ├── ConexionException
            ├── StandNoEncontradoException
            ├── EditorialNoEncontradaException
            ├── ReservaNoEncontradaException
            └── StandOcupadoException
```

**Dónde se capturan:** en `FileyControlador`, dentro de cada bloque `demoCRUD*()`,
usando `catch (FileyException ex)` para capturar cualquier excepción del sistema
sin acoplar el controlador a tipos de BD específicos.

---

## 6. JDBC — Implementación de Lecturas

Se usa JDBC con `PreparedStatement` y `ResultSet` en los tres DAO.
El patrón de lectura es consistente en los tres:

```java
// Ejemplo: StandDAO.leerTodos()
String sql = "SELECT id, nombre, metros_cuadrados, precio_metro_cuadrado, estado FROM stands ORDER BY id";

try (Connection conn = ConexionBD.obtenerConexion();
     PreparedStatement stmt = conn.prepareStatement(sql);
     ResultSet rs = stmt.executeQuery()) {

    while (rs.next()) {
        lista.add(mapear(rs));  // método privado de mapeo ResultSet → objeto Java
    }
} catch (SQLException e) {
    throw new ConexionException("Error leyendo stands: " + e.getMessage(), e);
}
```

Para `ReservaDAO` se usa `INNER JOIN` para reconstruir objetos `Reserva` completos
(con su `Stand` y su `Editorial`) en una sola consulta.

---

## 7. Compilación y Ejecución

```bash
# Windows (PowerShell)
javac -encoding UTF-8 -cp "lib/*" -d out \
    src/datos/*.java \
    src/excepciones/*.java \
    src/bd/*.java \
    src/mvc/*.java \
    src/MainFILEY.java

java -cp "out;lib/*" MainFILEY
```

> **Requisito:** archivo `.env` en la raíz del proyecto con:
> ```
> DATABASE_URL="jdbc:postgresql://...neon.tech/filey?sslmode=require"
> ```
