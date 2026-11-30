package com.ups.audiovisual.app;

import com.ups.audiovisual.controller.ContenidoController;
import com.ups.audiovisual.model.*;
import com.ups.audiovisual.repository.ContenidoRepository;
import com.ups.audiovisual.repository.CsvContenidoRepository;
import com.ups.audiovisual.service.ContenidoService;
import com.ups.audiovisual.service.GestorContenidoService;
import com.ups.audiovisual.view.VistaConsola;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Punto de entrada de la aplicación.
 * Ensambla el grafo de dependencias respetando el Principio de Inversión de Dependencias (DIP).
 */
public class Main {
    public static void main(String[] args) {
        Path rutaDatos = Paths.get("data");
        ContenidoRepository repository = new CsvContenidoRepository(rutaDatos);
        ContenidoService service = new GestorContenidoService(repository);

        // Sembrar datos iniciales si el repositorio está recién inicializado
        inicializarDatosDeDemostracionSiVacio(service);

        VistaConsola vista = new VistaConsola();
        ContenidoController controller = new ContenidoController(service, vista);

        controller.iniciar();
    }

    private static void inicializarDatosDeDemostracionSiVacio(ContenidoService service) {
        if (!service.listarTodos().isEmpty()) {
            return;
        }

        // 1. Película con actores
        Pelicula pelicula = new Pelicula(1, "Inception", 148, "Ciencia Ficción", "Warner Bros.");
        pelicula.agregarActor(new Actor(101, "Leonardo", "DiCaprio", "Estadounidense", 50, "Dom Cobb"));
        pelicula.agregarActor(new Actor(102, "Joseph", "Gordon-Levitt", "Estadounidense", 44, "Arthur"));
        pelicula.agregarActor(new Actor(103, "Elliot", "Page", "Canadiense", 38, "Ariadne"));
        service.registrarContenido(pelicula);

        // 2. Serie de TV con temporadas
        SerieTV serie = new SerieTV(2, "Breaking Bad", 47, "Drama / Crimen");
        serie.agregarTemporada(new Temporada(201, 1, "Temporada 1", 7, 2008));
        serie.agregarTemporada(new Temporada(202, 2, "Temporada 2", 13, 2009));
        serie.agregarTemporada(new Temporada(203, 3, "Temporada 3", 13, 2010));
        serie.agregarTemporada(new Temporada(204, 4, "Temporada 4", 13, 2011));
        serie.agregarTemporada(new Temporada(205, 5, "Temporada 5", 16, 2012));
        service.registrarContenido(serie);

        // 3. Documental con investigador principal y colaboradores
        Documental doc = new Documental(3, "Cosmos: A Spacetime Odyssey", 60, "Divulgación Científica", "Astrofísica");
        doc.setInvestigadorPrincipal(new Investigador(301, "Neil deGrasse Tyson", "Astrofísica", "Hayden Planetarium"));
        doc.agregarColaborador(new Investigador(302, "Ann Druyan", "Divulgación Científica", "Cosmos Studios"));
        doc.agregarColaborador(new Investigador(303, "Steven Soter", "Ciencias Planetarias", "Universidad de Cornell"));
        service.registrarContenido(doc);
    }
}
