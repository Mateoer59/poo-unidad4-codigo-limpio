package com.ups.audiovisual.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Entidad Serie de TV y Composición de Temporadas")
class SerieTVTest {
    private SerieTV serie;

    @BeforeEach
    void setUp() {
        serie = new SerieTV(20, "Dark", 55, "Ciencia Ficción / Misterio");
    }

    @Test
    @DisplayName("Debe agregar temporadas y calcular el total de episodios")
    void debeAgregarTemporadasYCalcularEpisodios() {
        serie.agregarTemporada(new Temporada(1, 1, "Secretos", 10, 2017));
        serie.agregarTemporada(new Temporada(2, 2, "La Materia Oscura", 8, 2019));
        serie.agregarTemporada(new Temporada(3, 3, "El Paraíso", 8, 2020));

        assertEquals(3, serie.getCantidadTemporadas());
        assertEquals(26, serie.obtenerTotalEpisodios());
    }

    @Test
    @DisplayName("Debe rechazar temporadas con número correlativo repetido")
    void debeRechazarTemporadaConMismoNumero() {
        serie.agregarTemporada(new Temporada(1, 1, "Temporada 1", 10, 2017));
        assertThrows(IllegalArgumentException.class, () ->
                serie.agregarTemporada(new Temporada(2, 1, "Temporada 1 duplicada", 8, 2018)));
    }

    @Test
    @DisplayName("Debe lanzar excepción si se intenta agregar una temporada nula")
    void debeFallarConTemporadaNula() {
        assertThrows(IllegalArgumentException.class, () -> serie.agregarTemporada(null));
    }
}
