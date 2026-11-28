package com.meloai.principal;

import com.meloai.dao.ProyectoDAO;
import com.meloai.modelo.Proyecto;
import com.meloai.util.Validador;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Menú de consola para administrar los proyectos musicales de MeloAI.
 * Permite insertar, consultar, actualizar y eliminar proyectos en la base de datos.
 */
public class Principal {

    private static final ProyectoDAO PROYECTO_DAO = new ProyectoDAO();
    private static final Scanner TECLADO = new Scanner(System.in, "UTF-8");
    private static boolean sinEntrada = false;

    public static void main(String[] args) {
        System.out.println("MeloAI - Módulo de proyectos");

        while (true) {
            mostrarMenu();
            String opcion = leerLinea("Elija una opción: ").trim();
            if (sinEntrada || opcion.equals("0")) {
                break;
            }

            switch (opcion) {
                case "1" -> insertarProyecto();
                case "2" -> listarProyectos();
                case "3" -> consultarPorId();
                case "4" -> buscarPorNombre();
                case "5" -> actualizarProyecto();
                case "6" -> eliminarProyecto();
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("Hasta luego.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("1. Insertar proyecto");
        System.out.println("2. Listar todos los proyectos");
        System.out.println("3. Consultar proyecto por id");
        System.out.println("4. Buscar proyectos por nombre");
        System.out.println("5. Actualizar proyecto");
        System.out.println("6. Eliminar proyecto");
        System.out.println("0. Salir");
    }

    // ---------- Opciones del menú ----------

    private static void insertarProyecto() {
        String nombre = leerLinea("Nombre del proyecto: ");
        String bpm = leerLinea("Tempo en BPM (20-300): ");
        String compases = leerLinea("Número de compases (1-64): ");
        String estado = leerLinea("Estado (borrador, en_progreso, finalizado): ");
        String email = leerLinea("Correo del propietario: ");

        List<String> errores = Validador.validarProyecto(nombre, bpm, compases, estado, email);
        if (!errores.isEmpty()) {
            mostrarErrores(errores);
            return;
        }

        Proyecto proyecto = new Proyecto(nombre.trim(), Validador.aEntero(bpm), Validador.aEntero(compases),
                estado.trim(), email.trim());
        try {
            int id = PROYECTO_DAO.insertar(proyecto);
            System.out.println("Proyecto guardado con el id " + id + ".");
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    private static void listarProyectos() {
        try {
            mostrarTabla(PROYECTO_DAO.listarTodos());
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    private static void consultarPorId() {
        Integer id = Validador.aEntero(leerLinea("Id del proyecto: "));
        if (id == null) {
            System.out.println("El id debe ser un número.");
            return;
        }

        try {
            Proyecto proyecto = PROYECTO_DAO.buscarPorId(id);
            if (proyecto == null) {
                System.out.println("No existe un proyecto con el id " + id + ".");
            } else {
                mostrarDetalle(proyecto);
            }
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    private static void buscarPorNombre() {
        String texto = leerLinea("Texto a buscar en el nombre: ").trim();
        if (texto.isEmpty()) {
            System.out.println("Escriba al menos una letra.");
            return;
        }

        try {
            mostrarTabla(PROYECTO_DAO.buscarPorNombre(texto));
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    private static void actualizarProyecto() {
        Integer id = Validador.aEntero(leerLinea("Id del proyecto a actualizar: "));
        if (id == null) {
            System.out.println("El id debe ser un número.");
            return;
        }

        try {
            Proyecto actual = PROYECTO_DAO.buscarPorId(id);
            if (actual == null) {
                System.out.println("No existe un proyecto con el id " + id + ".");
                return;
            }

            System.out.println("Deje vacío un dato para conservar el valor actual.");
            String nombre = leerConValorActual("Nombre", actual.getNombre());
            String bpm = leerConValorActual("BPM", String.valueOf(actual.getBpm()));
            String compases = leerConValorActual("Compases", String.valueOf(actual.getCompases()));
            String estado = leerConValorActual("Estado", actual.getEstado());
            String email = leerConValorActual("Correo del propietario", actual.getUsuarioEmail());

            List<String> errores = Validador.validarProyecto(nombre, bpm, compases, estado, email);
            if (!errores.isEmpty()) {
                mostrarErrores(errores);
                return;
            }

            actual.setNombre(nombre.trim());
            actual.setBpm(Validador.aEntero(bpm));
            actual.setCompases(Validador.aEntero(compases));
            actual.setEstado(estado.trim());
            actual.setUsuarioEmail(email.trim());

            if (PROYECTO_DAO.actualizar(actual)) {
                System.out.println("Proyecto actualizado.");
            } else {
                System.out.println("No se pudo actualizar el proyecto.");
            }
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    private static void eliminarProyecto() {
        Integer id = Validador.aEntero(leerLinea("Id del proyecto a eliminar: "));
        if (id == null) {
            System.out.println("El id debe ser un número.");
            return;
        }

        try {
            Proyecto proyecto = PROYECTO_DAO.buscarPorId(id);
            if (proyecto == null) {
                System.out.println("No existe un proyecto con el id " + id + ".");
                return;
            }

            mostrarDetalle(proyecto);
            String respuesta = leerLinea("¿Eliminar este proyecto? (s/n): ").trim();
            if (respuesta.equalsIgnoreCase("s")) {
                PROYECTO_DAO.eliminar(id);
                System.out.println("Proyecto eliminado.");
            } else {
                System.out.println("No se eliminó el proyecto.");
            }
        } catch (SQLException e) {
            mostrarErrorBaseDatos(e);
        }
    }

    // ---------- Apoyo para leer y mostrar datos ----------

    private static String leerLinea(String mensaje) {
        System.out.print(mensaje);
        if (!TECLADO.hasNextLine()) {
            sinEntrada = true;
            System.out.println();
            return "";
        }
        return TECLADO.nextLine();
    }

    private static String leerConValorActual(String campo, String valorActual) {
        String texto = leerLinea(campo + " [" + valorActual + "]: ");
        return texto.isBlank() ? valorActual : texto;
    }

    private static void mostrarTabla(List<Proyecto> proyectos) {
        if (proyectos.isEmpty()) {
            System.out.println("No hay proyectos para mostrar.");
            return;
        }

        System.out.printf("%-4s %-28s %-5s %-9s %-12s %-26s%n", "ID", "NOMBRE", "BPM", "COMPASES", "ESTADO", "PROPIETARIO");
        for (Proyecto p : proyectos) {
            System.out.printf("%-4d %-28s %-5d %-9d %-12s %-26s%n", p.getId(), p.getNombre(), p.getBpm(),
                    p.getCompases(), p.getEstado(), p.getUsuarioEmail());
        }
        System.out.println("Total: " + proyectos.size());
    }

    private static void mostrarDetalle(Proyecto p) {
        System.out.println("Id:           " + p.getId());
        System.out.println("Nombre:       " + p.getNombre());
        System.out.println("BPM:          " + p.getBpm());
        System.out.println("Compases:     " + p.getCompases());
        System.out.println("Estado:       " + p.getEstado());
        System.out.println("Propietario:  " + p.getUsuarioEmail());
        if (p.getFechaCreacion() != null) {
            System.out.println("Creado:       " + p.getFechaCreacion().toString().replace('T', ' '));
        }
    }

    private static void mostrarErrores(List<String> errores) {
        System.out.println("No se guardó. Corrija lo siguiente:");
        for (String error : errores) {
            System.out.println(" - " + error);
        }
    }

    private static void mostrarErrorBaseDatos(SQLException e) {
        System.out.println("Error con la base de datos: " + e.getMessage());
    }
}
