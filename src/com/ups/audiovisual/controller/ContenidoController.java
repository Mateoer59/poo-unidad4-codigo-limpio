package com.ups.audiovisual.controller;

import com.ups.audiovisual.model.*;
import com.ups.audiovisual.repository.CsvDataException;
import com.ups.audiovisual.service.ContenidoService;
import com.ups.audiovisual.view.VistaConsola;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador de la arquitectura MVC. Orquesta la interacción entre la vista en consola
 * y los servicios del dominio sin mezclar lógica de negocio ni I/O directo.
 */
public class ContenidoController {
    private final ContenidoService service;
    private final VistaConsola vista;

    public ContenidoController(ContenidoService service, VistaConsola vista) {
        this.service = Objects.requireNonNull(service, "El servicio no puede ser nulo.");
        this.vista = Objects.requireNonNull(vista, "La vista no puede ser nula.");
    }

    public void iniciar() {
        vista.mostrarBanner();
        boolean ejecutando = true;

        while (ejecutando) {
            vista.mostrarMenuPrincipal();
            int opcion = vista.leerEntero("");

            try {
                switch (opcion) {
                    case 1 -> listarContenidos();
                    case 2 -> consultarFichaTecnica();
                    case 3 -> buscarPorTitulo();
                    case 4 -> filtrarPorTipo();
                    case 5 -> registrarPelicula();
                    case 6 -> registrarSerieTV();
                    case 7 -> registrarDocumental();
                    case 8 -> recargarDatos();
                    case 9 -> sincronizarDatos();
                    case 0 -> {
                        vista.mostrarMensajeExito("Cerrando sesión del sistema. ¡Hasta pronto!");
                        ejecutando = false;
                    }
                    default -> vista.mostrarMensajeAlerta("Opción inválida. Seleccione una opción entre 0 y 9.");
                }
            } catch (CsvDataException | IllegalArgumentException e) {
                vista.mostrarMensajeError("Error de operación: " + e.getMessage());
            } catch (Exception e) {
                vista.mostrarMensajeError("Fallo inesperado: " + e.getMessage());
            }

            if (ejecutando) {
                vista.pausar();
            }
        }
    }

    private void listarContenidos() {
        List<ContenidoAudiovisual> lista = service.listarTodos();
        vista.mostrarCatalogo(lista);
    }

    private void consultarFichaTecnica() {
        int id = vista.leerEntero("Ingrese el ID del contenido a consultar: ");
        Optional<ContenidoAudiovisual> contenido = service.buscarPorId(id);
        if (contenido.isPresent()) {
            vista.mostrarFichaTecnica(contenido.get());
        } else {
            vista.mostrarMensajeAlerta("No se encontró ningún contenido con el ID proporcionado: " + id);
        }
    }

    private void buscarPorTitulo() {
        String criterio = vista.leerTexto("Ingrese término de búsqueda en título: ");
        List<ContenidoAudiovisual> resultados = service.buscarPorTitulo(criterio);
        vista.mostrarCatalogo(resultados);
    }

    private void filtrarPorTipo() {
        String tipo = vista.leerTexto("Ingrese el tipo a filtrar (Pelicula, Serie, Documental): ");
        List<ContenidoAudiovisual> resultados = service.filtrarPorTipo(tipo);
        vista.mostrarCatalogo(resultados);
    }

    private void registrarPelicula() {
        System.out.println("\n--- REGISTRO DE NUEVA PELÍCULA ---");
        int id = vista.leerEntero("ID único: ");
        String titulo = vista.leerTexto("Título: ");
        int duracion = vista.leerEntero("Duración en minutos: ");
        String genero = vista.leerTexto("Género cinematográfico: ");
        String estudio = vista.leerTexto("Estudio productor: ");

        Pelicula pelicula = new Pelicula(id, titulo, duracion, genero, estudio);

        int numActores = vista.leerEntero("¿Cuántos actores desea agregar al reparto inicial? (0 para omitir): ");
        for (int i = 1; i <= numActores; i++) {
            System.out.printf(" Actor #%d:\n", i);
            int idActor = vista.leerEntero("   ID Actor: ");
            String nombre = vista.leerTexto("   Nombre: ");
            String apellido = vista.leerTexto("   Apellido: ");
            String nac = vista.leerTexto("   Nacionalidad: ");
            int edad = vista.leerEntero("   Edad: ");
            String papel = vista.leerTexto("   Papel / Personaje: ");
            pelicula.agregarActor(new Actor(idActor, nombre, apellido, nac, edad, papel));
        }

        service.registrarContenido(pelicula);
        vista.mostrarMensajeExito("Película registrada y persistida satisfactoriamente.");
    }

    private void registrarSerieTV() {
        System.out.println("\n--- REGISTRO DE NUEVA SERIE DE TV ---");
        int id = vista.leerEntero("ID único: ");
        String titulo = vista.leerTexto("Título de la serie: ");
        int duracionProm = vista.leerEntero("Duración promedio por episodio (min): ");
        String genero = vista.leerTexto("Género: ");

        SerieTV serie = new SerieTV(id, titulo, duracionProm, genero);

        int numTemp = vista.leerEntero("¿Cuántas temporadas iniciales registrará? (0 para omitir): ");
        for (int i = 1; i <= numTemp; i++) {
            System.out.printf(" Temporada #%d:\n", i);
            int idTemp = vista.leerEntero("   ID Temporada: ");
            int numT = vista.leerEntero("   Número correlativo de temporada: ");
            String subtitulo = vista.leerTexto("   Subtítulo / Nombre de temporada: ");
            int episodios = vista.leerEntero("   Número de episodios: ");
            int anio = vista.leerEntero("   Año de estreno: ");
            serie.agregarTemporada(new Temporada(idTemp, numT, subtitulo, episodios, anio));
        }

        service.registrarContenido(serie);
        vista.mostrarMensajeExito("Serie de TV registrada y persistida satisfactoriamente.");
    }

    private void registrarDocumental() {
        System.out.println("\n--- REGISTRO DE NUEVO DOCUMENTAL ---");
        int id = vista.leerEntero("ID único: ");
        String titulo = vista.leerTexto("Título del documental: ");
        int duracion = vista.leerEntero("Duración total (min): ");
        String genero = vista.leerTexto("Género temático: ");
        String tema = vista.leerTexto("Línea de investigación / Tema central: ");

        Documental doc = new Documental(id, titulo, duracion, genero, tema);

        String asignaPrincipal = vista.leerTexto("¿Desea asignar un Investigador Principal? (S/N): ");
        if (asignaPrincipal.equalsIgnoreCase("S")) {
            int idInv = vista.leerEntero("   ID Investigador: ");
            String nombre = vista.leerTexto("   Nombre y Apellidos: ");
            String esp = vista.leerTexto("   Especialidad disciplinar: ");
            String inst = vista.leerTexto("   Institución de adscripción: ");
            doc.setInvestigadorPrincipal(new Investigador(idInv, nombre, esp, inst));
        }

        int numColab = vista.leerEntero("¿Cuántos colaboradores científicos desea registrar? (0 para omitir): ");
        for (int i = 1; i <= numColab; i++) {
            System.out.printf(" Colaborador #%d:\n", i);
            int idCol = vista.leerEntero("   ID Investigador: ");
            String nombre = vista.leerTexto("   Nombre y Apellidos: ");
            String esp = vista.leerTexto("   Especialidad: ");
            String inst = vista.leerTexto("   Institución: ");
            doc.agregarColaborador(new Investigador(idCol, nombre, esp, inst));
        }

        service.registrarContenido(doc);
        vista.mostrarMensajeExito("Documental registrado y persistido satisfactoriamente.");
    }

    private void recargarDatos() {
        service.recargarDesdeAlmacenamiento();
        vista.mostrarMensajeExito("Datos recargados exitosamente desde los archivos CSV.");
    }

    private void sincronizarDatos() {
        service.sincronizarAlmacenamiento();
        vista.mostrarMensajeExito("Sincronización forzada completada en almacenamiento CSV.");
    }
}
