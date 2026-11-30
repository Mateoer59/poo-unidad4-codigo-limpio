package com.ups.audiovisual.repository;

import com.ups.audiovisual.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Repositorio de Persistencia CSV (Etapa 1)")
class CsvContenidoRepositoryTest {

    @Test
    @DisplayName("Debe persistir y recuperar integralmente películas, series, documentales y sus entidades hijas")
    void debePersistirYRecuperarTodoElCatalogo(@TempDir Path tempDir) {
        CsvContenidoRepository repo = new CsvContenidoRepository(tempDir);

        Pelicula p = new Pelicula(1, "The Matrix", 136, "Ciencia Ficción", "Warner Bros.");
        p.agregarActor(new Actor(10, "Keanu", "Reeves", "Libanés/Canadiense", 59, "Neo"));

        SerieTV s = new SerieTV(2, "Sherlock", 90, "Misterio");
        s.agregarTemporada(new Temporada(20, 1, "Estudio en Rosa", 3, 2010));

        Documental d = new Documental(3, "Chasing Coral", 89, "Documental", "Arrecifes y Cambio Climático");
        d.setInvestigadorPrincipal(new Investigador(30, "Richard Vevers", "Conservación Marina", "The Ocean Agency"));

        repo.guardarTodos(List.of(p, s, d));

        // Instanciar un nuevo repositorio sobre el mismo directorio para validar lectura desde cero
        CsvContenidoRepository repoLectura = new CsvContenidoRepository(tempDir);
        List<ContenidoAudiovisual> recuperados = repoLectura.cargarTodos();

        assertEquals(3, recuperados.size());

        Optional<ContenidoAudiovisual> optP = repoLectura.buscarPorId(1);
        assertTrue(optP.isPresent());
        assertInstanceOf(Pelicula.class, optP.get());
        Pelicula pLeida = (Pelicula) optP.get();
        assertEquals("The Matrix", pLeida.getTitulo());
        assertEquals(1, pLeida.getActores().size());
        assertEquals("Keanu Reeves", pLeida.getActores().get(0).getNombreCompleto());

        Optional<ContenidoAudiovisual> optS = repoLectura.buscarPorId(2);
        assertTrue(optS.isPresent());
        assertInstanceOf(SerieTV.class, optS.get());
        SerieTV sLeida = (SerieTV) optS.get();
        assertEquals(1, sLeida.getCantidadTemporadas());
        assertEquals(3, sLeida.obtenerTotalEpisodios());

        Optional<ContenidoAudiovisual> optD = repoLectura.buscarPorId(3);
        assertTrue(optD.isPresent());
        assertInstanceOf(Documental.class, optD.get());
        Documental dLeido = (Documental) optD.get();
        assertTrue(dLeido.getInvestigadorPrincipal().isPresent());
        assertEquals("Richard Vevers", dLeido.getInvestigadorPrincipal().get().getNombre());
    }

    @Test
    @DisplayName("Debe lanzar CsvDataException cuando una línea de contenidos está malformada o incompleta")
    void debeLanzarExcepcionConLineaIncompleta(@TempDir Path tempDir) throws IOException {
        Path archivo = tempDir.resolve("contenidos.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write("id,tipo,titulo,duracion,genero,atributoEspecifico\n");
            writer.write("1,PELICULA,FaltanColumnas\n"); // Solo 3 columnas
        }

        CsvContenidoRepository repo = new CsvContenidoRepository(tempDir);
        assertThrows(CsvDataException.class, repo::cargarTodos);
    }

    @Test
    @DisplayName("Debe lanzar CsvDataException cuando un dato numérico es corrupto")
    void debeLanzarExcepcionConNumeroCorrupto(@TempDir Path tempDir) throws IOException {
        Path archivo = tempDir.resolve("contenidos.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write("id,tipo,titulo,duracion,genero,atributoEspecifico\n");
            writer.write("NO_NUMERICO,PELICULA,Avatar,162,Ciencia Ficcion,Fox\n");
        }

        CsvContenidoRepository repo = new CsvContenidoRepository(tempDir);
        assertThrows(CsvDataException.class, repo::cargarTodos);
    }
}
