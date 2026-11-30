package com.ups.audiovisual.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Entidad Película y Agregación de Actores")
class PeliculaTest {
    private Pelicula pelicula;
    private Actor actor1;
    private Actor actor2;

    @BeforeEach
    void setUp() {
        pelicula = new Pelicula(1, "Oppenheimer", 180, "Biográfico / Drama", "Universal Pictures");
        actor1 = new Actor(1, "Cillian", "Murphy", "Irlandés", 48, "J. Robert Oppenheimer");
        actor2 = new Actor(2, "Emily", "Blunt", "Británica", 41, "Katherine Oppenheimer");
    }

    @Test
    @DisplayName("Debe agregar actores y no permitir duplicados por ID")
    void debeGestionarRepartoSinDuplicados() {
        pelicula.agregarActor(actor1);
        pelicula.agregarActor(actor2);
        pelicula.agregarActor(actor1); // Intento de duplicación

        assertEquals(2, pelicula.getActores().size());
        assertTrue(pelicula.getActores().contains(actor1));
        assertTrue(pelicula.getActores().contains(actor2));
    }

    @Test
    @DisplayName("La lista de actores debe ser inmutable hacia el exterior")
    void debeGarantizarInmutabilidadDeListaExterna() {
        pelicula.agregarActor(actor1);
        assertThrows(UnsupportedOperationException.class, () ->
                pelicula.getActores().add(actor2));
    }

    @Test
    @DisplayName("Debe remover un actor por ID correctamente")
    void debeRemoverActorExistente() {
        pelicula.agregarActor(actor1);
        pelicula.agregarActor(actor2);

        boolean removido = pelicula.removerActor(1);
        assertTrue(removido);
        assertEquals(1, pelicula.getActores().size());
        assertFalse(pelicula.getActores().contains(actor1));
    }

    @Test
    @DisplayName("La ficha técnica debe contener el estudio y los actores agregados")
    void debeGenerarFichaTecnicaCompleta() {
        pelicula.agregarActor(actor1);
        String ficha = pelicula.obtenerFichaTecnica();

        assertTrue(ficha.contains("Oppenheimer"));
        assertTrue(ficha.contains("Universal Pictures"));
        assertTrue(ficha.contains("Cillian Murphy"));
    }
}
