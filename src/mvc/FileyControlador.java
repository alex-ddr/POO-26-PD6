package mvc;

import datos.Editorial;
import datos.EstadoStand;
import datos.Reserva;
import datos.Stand;
import excepciones.FileyException;

import java.time.LocalDate;
import java.util.List;

public class FileyControlador {

    private final FileyModelo modelo;
    private final FileyVista  vista;

    public FileyControlador(FileyModelo modelo, FileyVista vista) {
        this.modelo = modelo;
        this.vista  = vista;
    }

    public void ejecutarDemoCompleto() {
        vista.mostrarSeccion("PRUEBA DE CONEXION A LA BASE DE DATOS");
        boolean conectado = modelo.verificarConexionBD();
        vista.mostrarEstadoConexion(conectado);
        if (!conectado) return;

        demoCRUDStands();
        demoCRUDEditoriales();
        demoCRUDReservas();
    }

    private void demoCRUDStands() {
        vista.mostrarSeccion("CRUD: STANDS");

        List<Stand> antes = modelo.obtenerStands();
        vista.mostrarListaStands(antes);

        Stand nuevo = new Stand(0, "Stand Demo PD5", 20.0, 150.0, EstadoStand.DISPONIBLE);
        int idCreado = -1;
        try {
            idCreado = modelo.crearStand(nuevo);
            vista.mostrarMensaje("CREATE -> Stand insertado con ID: " + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }

        try {
            Stand encontrado = modelo.obtenerStandPorId(idCreado);
            vista.mostrarStand(encontrado, "READ por ID=" + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        Stand actualizado = new Stand(idCreado, "Stand Demo PD5 - ACTUALIZADO", 25.0, 180.0, EstadoStand.DISPONIBLE);
        try {
            modelo.actualizarStand(actualizado);
            vista.mostrarStand(modelo.obtenerStandPorId(idCreado), "UPDATE verificado");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        try {
            modelo.eliminarStand(idCreado);
            vista.mostrarMensaje("DELETE -> Stand ID " + idCreado + " eliminado correctamente.");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        vista.mostrarMensaje("Demo excepcion StandNoEncontradoException (ID=99999):");
        try {
            modelo.obtenerStandPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    private void demoCRUDEditoriales() {
        vista.mostrarSeccion("CRUD: EDITORIALES");

        List<Editorial> antes = modelo.obtenerEditoriales();
        vista.mostrarListaEditoriales(antes);

        Editorial nueva = new Editorial(0, "Editorial Demo PD5", "demo@pd5.com");
        int idCreado = -1;
        try {
            idCreado = modelo.crearEditorial(nueva);
            vista.mostrarMensaje("CREATE -> Editorial insertada con ID: " + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }

        try {
            Editorial encontrada = modelo.obtenerEditorialPorId(idCreado);
            vista.mostrarEditorial(encontrada, "READ por ID=" + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        Editorial actualizada = new Editorial(idCreado, "Editorial Demo - ACTUALIZADA", "nuevo@pd5.com");
        try {
            modelo.actualizarEditorial(actualizada);
            vista.mostrarEditorial(modelo.obtenerEditorialPorId(idCreado), "UPDATE verificado");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        try {
            modelo.eliminarEditorial(idCreado);
            vista.mostrarMensaje("DELETE -> Editorial ID " + idCreado + " eliminada correctamente.");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        vista.mostrarMensaje("Demo excepcion EditorialNoEncontradaException (ID=99999):");
        try {
            modelo.obtenerEditorialPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    private void demoCRUDReservas() {
        vista.mostrarSeccion("CRUD: RESERVACIONES");

        List<Reserva> antes = modelo.obtenerReservaciones();
        vista.mostrarListaReservaciones(antes);

        List<Stand> stands = modelo.obtenerStands();
        List<Editorial> editoriales = modelo.obtenerEditoriales();

        if (stands.isEmpty() || editoriales.isEmpty()) {
            vista.mostrarMensaje("No hay stands o editoriales existentes para demo de Reserva. Saltando CREATE/UPDATE/DELETE.");
            return;
        }

        Stand standDisponible = null;
        for (Stand s : stands) {
            if (s.getEstado() == EstadoStand.DISPONIBLE) {
                standDisponible = s;
                break;
            }
        }
        if (standDisponible == null) {
            vista.mostrarMensaje("No hay stands DISPONIBLES. Demo de Reserva omitida.");
        } else {
            Editorial editorial = editoriales.get(0);
            Reserva nuevaReserva = new Reserva(0, standDisponible, editorial,
                    LocalDate.now(), 3000.0, 1500.0, false);

            int idCreado = -1;
            try {
                idCreado = modelo.crearReserva(nuevaReserva);
                vista.mostrarMensaje("CREATE -> Reserva insertada con ID: " + idCreado
                        + " (Stand #" + standDisponible.getId() + " ahora RESERVADO)");
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }

            if (idCreado > 0) {
                try {
                    Reserva encontrada = modelo.obtenerReservaPorId(idCreado);
                    vista.mostrarReserva(encontrada, "READ por ID=" + idCreado);
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }

                try {
                    Reserva actual = modelo.obtenerReservaPorId(idCreado);
                    Reserva modificada = new Reserva(idCreado, actual.getStand(), actual.getEditorial(),
                            actual.getFechaReserva(), 3200.0, 3200.0, true);
                    modelo.actualizarReserva(modificada);
                    vista.mostrarReserva(modelo.obtenerReservaPorId(idCreado), "UPDATE verificado");
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }

                try {
                    modelo.eliminarReserva(idCreado);
                    vista.mostrarMensaje("DELETE -> Reserva ID " + idCreado
                            + " eliminada. Stand #" + standDisponible.getId() + " liberado a DISPONIBLE.");
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }
            }
        }

        Stand standNoDisponible = null;
        for (Stand s : modelo.obtenerStands()) {
            if (s.getEstado() != EstadoStand.DISPONIBLE) {
                standNoDisponible = s;
                break;
            }
        }
        if (standNoDisponible != null && !editoriales.isEmpty()) {
            vista.mostrarMensaje("Demo excepcion StandOcupadoException (stand ID="
                    + standNoDisponible.getId() + " estado=" + standNoDisponible.getEstado() + "):");
            try {
                Reserva invalida = new Reserva(0, standNoDisponible, editoriales.get(0),
                        LocalDate.now(), 1000.0, 500.0, false);
                modelo.crearReserva(invalida);
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }

        vista.mostrarMensaje("Demo excepcion ReservaNoEncontradaException (ID=99999):");
        try {
            modelo.obtenerReservaPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        System.out.println();
    }

    public void iniciarLecturaYPresentacion() {
        ejecutarDemoCompleto();
    }
}
