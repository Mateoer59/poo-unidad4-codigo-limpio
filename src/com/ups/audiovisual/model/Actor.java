package com.ups.audiovisual.model;

import java.util.Objects;

/**
 * Representa a un actor que forma parte del reparto de una producción audiovisual.
 */
public class Actor {
    private final int id;
    private final String nombre;
    private final String apellido;
    private final String nacionalidad;
    private final int edad;
    private final String papel;

    public Actor(int id, String nombre, String apellido, String nacionalidad, int edad, String papel) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del actor debe ser un entero positivo.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del actor no puede estar vacío.");
        }
        if (apellido == null || apellido.isBlank()) {
            throw new IllegalArgumentException("El apellido del actor no puede estar vacío.");
        }
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa.");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.nacionalidad = (nacionalidad == null || nacionalidad.isBlank()) ? "Desconocida" : nacionalidad.trim();
        this.edad = edad;
        this.papel = (papel == null || papel.isBlank()) ? "Reparto" : papel.trim();
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public int getEdad() {
        return edad;
    }

    public String getPapel() {
        return papel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Actor actor = (Actor) o;
        return id == actor.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s (Nac: %s, %d años) como '%s'", getNombreCompleto(), nacionalidad, edad, papel);
    }
}
