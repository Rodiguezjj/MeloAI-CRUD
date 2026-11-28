package com.meloai.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validaciones de los datos de un proyecto. Se usan tanto en la consola
 * como en el formulario web, para que las reglas sean las mismas.
 */
public final class Validador {

    public static final int LONGITUD_MAXIMA_NOMBRE = 80;
    public static final int LONGITUD_MAXIMA_EMAIL = 120;
    public static final int BPM_MINIMO = 20;
    public static final int BPM_MAXIMO = 300;
    public static final int COMPASES_MINIMO = 1;
    public static final int COMPASES_MAXIMO = 64;
    public static final List<String> ESTADOS_VALIDOS = List.of("borrador", "en_progreso", "finalizado");

    private static final Pattern PATRON_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    private Validador() {
    }

    /** Convierte el texto a entero; devuelve null si no es un número válido. */
    public static Integer aEntero(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Devuelve la lista de errores encontrados; si está vacía, los datos son válidos. */
    public static List<String> validarProyecto(String nombre, String bpm, String compases,
                                               String estado, String email) {
        List<String> errores = new ArrayList<>();

        if (nombre == null || nombre.isBlank()) {
            errores.add("El nombre del proyecto es obligatorio.");
        } else if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            errores.add("El nombre no puede superar los " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }

        Integer bpmNumero = aEntero(bpm);
        if (bpmNumero == null || bpmNumero < BPM_MINIMO || bpmNumero > BPM_MAXIMO) {
            errores.add("El tempo (BPM) debe ser un número entre " + BPM_MINIMO + " y " + BPM_MAXIMO + ".");
        }

        Integer compasesNumero = aEntero(compases);
        if (compasesNumero == null || compasesNumero < COMPASES_MINIMO || compasesNumero > COMPASES_MAXIMO) {
            errores.add("Los compases deben ser un número entre " + COMPASES_MINIMO + " y " + COMPASES_MAXIMO + ".");
        }

        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            errores.add("El estado debe ser borrador, en_progreso o finalizado.");
        }

        if (email == null || email.isBlank()) {
            errores.add("El correo del propietario es obligatorio.");
        } else if (email.trim().length() > LONGITUD_MAXIMA_EMAIL
                || !PATRON_EMAIL.matcher(email.trim()).matches()) {
            errores.add("El correo del propietario no tiene un formato válido.");
        }

        return errores;
    }
}
