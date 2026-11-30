package com.ups.audiovisual.model;

import java.util.Objects;

/**
 * Abstracción base para todas las producciones audiovisuales del catálogo.
 * Define la identidad, temporalidad y caracterización temática de cada obra.
 */
public abstract class ContenidoAudiovisual {
    private final int id;
    private String titulo;
    private int duracionEnMinutos;
    private String genero;

    protected ContenidoAudiovisual(int id, String titulo, int duracionEnMinutos, String genero) {
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador del contenido debe ser mayor a cero.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la obra no puede ser nulo ni estar vacío.");
        }
        if (duracionEnMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser estrictamente positiva (en minutos).");
        }
        if (genero == null || genero.isBlank()) {
            throw new IllegalArgumentException("El género audiovisual debe especificarse.");
        }

        this.id = id;
        this.titulo = titulo.trim();
        this.duracionEnMinutos = duracionEnMinutos;
        this.genero = genero.trim();
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String nuevoTitulo) {
        if (nuevoTitulo == null || nuevoTitulo.isBlank()) {
            throw new IllegalArgumentException("El título actualizado no puede estar vacío.");
        }
        this.titulo = nuevoTitulo.trim();
    }

    public int getDuracionEnMinutos() {
        return duracionEnMinutos;
    }

    public void setDuracionEnMinutos(int nuevaDuracion) {
        if (nuevaDuracion <= 0) {
            throw new IllegalArgumentException("La duración actualizada debe ser positiva.");
        }
        this.duracionEnMinutos = nuevaDuracion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String nuevoGenero) {
        if (nuevoGenero == null || nuevoGenero.isBlank()) {
            throw new IllegalArgumentException("El género actualizado no puede estar vacío.");
        }
        this.genero = nuevoGenero.trim();
    }

    /**
     * Retorna la categoría concreta de la obra audiovisual (Pelicula, SerieTV, Documental).
     */
    public abstract String getTipo();

    /**
     * Genera un reporte formateado con los datos específicos y entidades vinculadas.
     */
    public abstract String obtenerFichaTecnica();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContenidoAudiovisual that = (ContenidoAudiovisual) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s #%d] %s (%d min) - %s", getTipo(), id, titulo, duracionEnMinutos, genero);
    }
}
