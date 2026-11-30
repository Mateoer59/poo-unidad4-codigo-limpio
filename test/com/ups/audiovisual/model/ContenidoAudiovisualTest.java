package com.ups.audiovisual.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Modelo Base ContenidoAudiovisual")
class ContenidoAudiovisualTest {

    private static class ContenidoConcreto extends ContenidoAudiovisual {
        public ContenidoConcreto(int id, String titulo, int duracion, String genero) {
            super(id, titulo, duracion, genero);
        }

        @Override
        public String getTipo() {
            return "Prueba";
        }

        @Override
        public String obtenerFichaTecnica() {
            return "Ficha de prueba";
        }
    }

    @Test
    @DisplayName("Debe instanciar correctamente con parámetros válidos")
    void debeInstanciarCorrectamenteConParametrosValidos() {
        ContenidoAudiovisual contenido = new ContenidoConcreto(10, "Interstellar", 169, "Ciencia Ficción");

        assertEquals(10, contenido.getId());
        assertEquals("Interstellar", contenido.getTitulo());
        assertEquals(169, contenido.getDuracionEnMinutos());
        assertEquals("Ciencia Ficción", contenido.getGenero());
        assertEquals("Prueba", contenido.getTipo());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el ID es menor o igual a cero")
    void debeFallarSiIdEsInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(0, "Título", 100, "Drama"));
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(-5, "Título", 100, "Drama"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el título es nulo o en blanco")
    void debeFallarSiTituloEsVacioONulo() {
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(1, null, 120, "Acción"));
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(1, "   ", 120, "Acción"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si la duración no es positiva")
    void debeFallarSiDuracionEsMenorOIgualAZero() {
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(1, "Válido", 0, "Comedia"));
        assertThrows(IllegalArgumentException.class, () ->
                new ContenidoConcreto(1, "Válido", -40, "Comedia"));
    }

    @Test
    @DisplayName("Debe actualizar título y duración respetando validaciones")
    void debePermitirMutacionControlada() {
        ContenidoAudiovisual c = new ContenidoConcreto(2, "Inicial", 90, "Terror");
        c.setTitulo("Actualizado");
        c.setDuracionEnMinutos(115);
        c.setGenero("Suspenso");

        assertEquals("Actualizado", c.getTitulo());
        assertEquals(115, c.getDuracionEnMinutos());
        assertEquals("Suspenso", c.getGenero());
    }
}
