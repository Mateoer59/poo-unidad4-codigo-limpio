package com.ups.audiovisual.model;

import java.util.Objects;

/**
 * Representa a un investigador o consultor científico asociado a documentales.
 */
public class Investigador {
    private final int id;
    private final String nombre;
    private final String especialidad;
    private final String institucion;

    public Investigador(int id, String nombre, String especialidad, String institucion) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del investigador debe ser positivo.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del investigador es obligatorio.");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.especialidad = (especialidad == null || especialidad.isBlank()) ? "General" : especialidad.trim();
        this.institucion = (institucion == null || institucion.isBlank()) ? "Independiente" : institucion.trim();
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String getInstitucion() {
        return institucion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Investigador that = (Investigador) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s (%s - %s)", nombre, especialidad, institucion);
    }
}
