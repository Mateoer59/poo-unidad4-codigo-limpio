package com.ups.audiovisual.model;

import java.util.Objects;

/**
 * Representa una temporada específica de una serie de televisión.
 */
public class Temporada {
    private final int id;
    private final int numeroTemporada;
    private final String tituloTemporada;
    private final int numeroEpisodios;
    private final int anioEstreno;

    public Temporada(int id, int numeroTemporada, String tituloTemporada, int numeroEpisodios, int anioEstreno) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de temporada debe ser mayor que cero.");
        }
        if (numeroTemporada <= 0) {
            throw new IllegalArgumentException("El número de temporada debe ser positivo.");
        }
        if (numeroEpisodios <= 0) {
            throw new IllegalArgumentException("La cantidad de episodios debe ser positiva.");
        }
        if (anioEstreno < 1900) {
            throw new IllegalArgumentException("El año de estreno no es válido.");
        }

        this.id = id;
        this.numeroTemporada = numeroTemporada;
        this.tituloTemporada = (tituloTemporada == null || tituloTemporada.isBlank())
                ? "Temporada " + numeroTemporada
                : tituloTemporada.trim();
        this.numeroEpisodios = numeroEpisodios;
        this.anioEstreno = anioEstreno;
    }

    public int getId() {
        return id;
    }

    public int getNumeroTemporada() {
        return numeroTemporada;
    }

    public String getTituloTemporada() {
        return tituloTemporada;
    }

    public int getNumeroEpisodios() {
        return numeroEpisodios;
    }

    public int getAnioEstreno() {
        return anioEstreno;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Temporada temporada = (Temporada) o;
        return id == temporada.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("T%d: \"%s\" (%d) - %d episodios",
                numeroTemporada, tituloTemporada, anioEstreno, numeroEpisodios);
    }
}
