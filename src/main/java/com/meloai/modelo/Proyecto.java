package com.meloai.modelo;

import java.time.LocalDateTime;

/**
 * Proyecto musical que crea un usuario en MeloAI.
 * Corresponde a una fila de la tabla proyectos.
 */
public class Proyecto {

    private int id;
    private String nombre;
    private int bpm;
    private int compases;
    private String estado;
    private String usuarioEmail;
    private LocalDateTime fechaCreacion;

    public Proyecto() {
    }

    public Proyecto(String nombre, int bpm, int compases, String estado, String usuarioEmail) {
        this.nombre = nombre;
        this.bpm = bpm;
        this.compases = compases;
        this.estado = estado;
        this.usuarioEmail = usuarioEmail;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getBpm() {
        return bpm;
    }

    public void setBpm(int bpm) {
        this.bpm = bpm;
    }

    public int getCompases() {
        return compases;
    }

    public void setCompases(int compases) {
        this.compases = compases;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return String.format("Proyecto[id=%d, nombre=%s, bpm=%d, compases=%d, estado=%s]",
                id, nombre, bpm, compases, estado);
    }
}
