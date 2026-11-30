package com.ups.audiovisual.service;

import com.ups.audiovisual.model.*;
import com.ups.audiovisual.repository.ContenidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Capa de Servicio y Lógica de Negocio")
class GestorContenidoServiceTest {

    private static class RepositorioEnMemoria implements ContenidoRepository {
        private final List<ContenidoAudiovisual> lista = new ArrayList<>();

        @Override
        public List<ContenidoAudiovisual> cargarTodos() {
            return new ArrayList<>(lista);
        }

        @Override
        public void guardarTodos(List<ContenidoAudiovisual> contenidos) {
            lista.clear();
            lista.addAll(contenidos);
        }

        @Override
        public Optional<ContenidoAudiovisual> buscarPorId(int id) {
            return lista.stream().filter(c -> c.getId() == id).findFirst();
        }

        @Override
        public void guardarContenido(ContenidoAudiovisual contenido) {
            lista.removeIf(c -> c.getId() == contenido.getId());
            lista.add(contenido);
        }

        @Override
        public void eliminarPorId(int id) {
            lista.removeIf(c -> c.getId() == id);
        }
    }

    private GestorContenidoService service;

    @BeforeEach
    void setUp() {
        ContenidoRepository fakeRepo = new RepositorioEnMemoria();
        fakeRepo.guardarTodos(List.of(
                new Pelicula(1, "Gladiator", 155, "Acción", "DreamWorks"),
                new SerieTV(2, "Stranger Things", 50, "Misterio"),
                new Documental(3, "Planet Earth II", 58, "Naturaleza", "Biomas del mundo")
        ));
        service = new GestorContenidoService(fakeRepo);
    }

    @Test
    @DisplayName("Debe listar todos los contenidos iniciales")
    void debeListarTodosLosContenidos() {
        assertEquals(3, service.listarTodos().size());
    }

    @Test
    @DisplayName("Debe buscar correctamente por ID existente")
    void debeBuscarPorIdExitosamente() {
        Optional<ContenidoAudiovisual> c = service.buscarPorId(2);
        assertTrue(c.isPresent());
        assertEquals("Stranger Things", c.get().getTitulo());
    }

    @Test
    @DisplayName("Debe buscar coincidencias por título ignorando mayúsculas y minúsculas")
    void debeBuscarPorCriterioDeTitulo() {
        List<ContenidoAudiovisual> res = service.buscarPorTitulo("glad");
        assertEquals(1, res.size());
        assertEquals("Gladiator", res.get(0).getTitulo());
    }

    @Test
    @DisplayName("Debe filtrar por tipo de contenido")
    void debeFiltrarPorTipoDeContenido() {
        List<ContenidoAudiovisual> peliculas = service.filtrarPorTipo("Película");
        assertEquals(1, peliculas.size());
        assertEquals("Gladiator", peliculas.get(0).getTitulo());

        List<ContenidoAudiovisual> series = service.filtrarPorTipo("Serie");
        assertEquals(1, series.size());
        assertEquals("Stranger Things", series.get(0).getTitulo());
    }

    @Test
    @DisplayName("Debe rechazar el registro de un contenido con ID duplicado")
    void debeRechazarRegistroConIdDuplicado() {
        Pelicula duplicada = new Pelicula(1, "Otra Película", 120, "Drama", "Sony");
        assertThrows(IllegalArgumentException.class, () -> service.registrarContenido(duplicada));
    }

    @Test
    @DisplayName("Debe eliminar un contenido existente y sincronizar")
    void debeEliminarContenidoExistente() {
        service.eliminarContenido(2);
        assertEquals(2, service.listarTodos().size());
        assertTrue(service.buscarPorId(2).isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar excepción al intentar eliminar un ID inexistente")
    void debeFallarAlEliminarIdInexistente() {
        assertThrows(NoSuchElementException.class, () -> service.eliminarContenido(999));
    }
}
