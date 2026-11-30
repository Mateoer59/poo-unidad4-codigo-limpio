package com.ups.audiovisual.repository;

import com.ups.audiovisual.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Implementación de persistencia basada en archivos de texto plano CSV.
 * Aplica el principio de Responsabilidad Única delegando la lectura y escritura de cada entidad en métodos atómicos.
 */
public class CsvContenidoRepository implements ContenidoRepository {
    private final Path directorioDatos;
    private final Path archivoContenidos;
    private final Path archivoActores;
    private final Path archivoTemporadas;
    private final Path archivoInvestigadores;

    public CsvContenidoRepository(Path directorioDatos) {
        this.directorioDatos = Objects.requireNonNull(directorioDatos, "La ruta de datos no puede ser nula.");
        this.archivoContenidos = directorioDatos.resolve("contenidos.csv");
        this.archivoActores = directorioDatos.resolve("actores.csv");
        this.archivoTemporadas = directorioDatos.resolve("temporadas.csv");
        this.archivoInvestigadores = directorioDatos.resolve("investigadores.csv");
        asegurarDirectorioYArchivos();
    }

    private void asegurarDirectorioYArchivos() {
        try {
            if (!Files.exists(directorioDatos)) {
                Files.createDirectories(directorioDatos);
            }
            crearSiNoExiste(archivoContenidos, "id,tipo,titulo,duracion,genero,atributoEspecifico");
            crearSiNoExiste(archivoActores, "id,contenidoId,nombre,apellido,nacionalidad,edad,papel");
            crearSiNoExiste(archivoTemporadas, "id,contenidoId,numeroTemporada,tituloTemporada,numeroEpisodios,anioEstreno");
            crearSiNoExiste(archivoInvestigadores, "id,contenidoId,tipoRelacion,nombre,especialidad,institucion");
        } catch (IOException e) {
            throw new CsvDataException("No se pudo inicializar el entorno de almacenamiento CSV", e);
        }
    }

    private void crearSiNoExiste(Path ruta, String cabecera) throws IOException {
        if (!Files.exists(ruta)) {
            try (BufferedWriter writer = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
                writer.write(cabecera);
                writer.newLine();
            }
        }
    }

    @Override
    public List<ContenidoAudiovisual> cargarTodos() {
        Map<Integer, ContenidoAudiovisual> mapaContenidos = leerContenidosBase();
        vincularActores(mapaContenidos);
        vincularTemporadas(mapaContenidos);
        vincularInvestigadores(mapaContenidos);
        return new ArrayList<>(mapaContenidos.values());
    }

    @Override
    public Optional<ContenidoAudiovisual> buscarPorId(int id) {
        return cargarTodos().stream().filter(c -> c.getId() == id).findFirst();
    }

    @Override
    public void guardarContenido(ContenidoAudiovisual nuevo) {
        List<ContenidoAudiovisual> actuales = cargarTodos();
        actuales.removeIf(c -> c.getId() == nuevo.getId());
        actuales.add(nuevo);
        guardarTodos(actuales);
    }

    @Override
    public void eliminarPorId(int id) {
        List<ContenidoAudiovisual> actuales = cargarTodos();
        boolean removido = actuales.removeIf(c -> c.getId() == id);
        if (removido) {
            guardarTodos(actuales);
        }
    }

    @Override
    public void guardarTodos(List<ContenidoAudiovisual> contenidos) {
        Objects.requireNonNull(contenidos, "La lista de contenidos no puede ser nula.");
        escribirContenidosBase(contenidos);
        escribirActores(contenidos);
        escribirTemporadas(contenidos);
        escribirInvestigadores(contenidos);
    }

    private Map<Integer, ContenidoAudiovisual> leerContenidosBase() {
        Map<Integer, ContenidoAudiovisual> mapa = new LinkedHashMap<>();
        if (!Files.exists(archivoContenidos)) return mapa;

        try (BufferedReader reader = Files.newBufferedReader(archivoContenidos, StandardCharsets.UTF_8)) {
            String linea = reader.readLine(); // Cabecera
            int numLinea = 1;

            while ((linea = reader.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;

                String[] tokens = linea.split(",", -1);
                if (tokens.length < 6) {
                    throw new CsvDataException(String.format("Línea %d incompleta en contenidos.csv", numLinea));
                }

                try {
                    int id = Integer.parseInt(tokens[0].trim());
                    String tipo = tokens[1].trim();
                    String titulo = tokens[2].trim();
                    int duracion = Integer.parseInt(tokens[3].trim());
                    String genero = tokens[4].trim();
                    String atributo = tokens[5].trim();

                    ContenidoAudiovisual contenido = instanciarContenido(id, tipo, titulo, duracion, genero, atributo);
                    mapa.put(id, contenido);
                } catch (NumberFormatException e) {
                    throw new CsvDataException(String.format("Dato numérico inválido en línea %d de contenidos.csv", numLinea), e);
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Fallo de lectura en contenidos.csv", e);
        }
        return mapa;
    }

    private ContenidoAudiovisual instanciarContenido(int id, String tipo, String titulo, int duracion, String genero, String atributo) {
        switch (tipo.toUpperCase()) {
            case "PELICULA":
            case "PELÍCULA":
                return new Pelicula(id, titulo, duracion, genero, atributo);
            case "SERIETV":
            case "SERIE DE TV":
                return new SerieTV(id, titulo, duracion, genero);
            case "DOCUMENTAL":
                return new Documental(id, titulo, duracion, genero, atributo);
            default:
                throw new CsvDataException("Tipo de contenido no reconocido: " + tipo);
        }
    }

    private void vincularActores(Map<Integer, ContenidoAudiovisual> mapa) {
        if (!Files.exists(archivoActores)) return;

        try (BufferedReader reader = Files.newBufferedReader(archivoActores, StandardCharsets.UTF_8)) {
            reader.readLine(); // Cabecera
            String linea;
            int numLinea = 1;

            while ((linea = reader.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;
                String[] t = linea.split(",", -1);
                if (t.length < 7) continue;

                try {
                    int idActor = Integer.parseInt(t[0].trim());
                    int contenidoId = Integer.parseInt(t[1].trim());
                    String nombre = t[2].trim();
                    String apellido = t[3].trim();
                    String nacionalidad = t[4].trim();
                    int edad = Integer.parseInt(t[5].trim());
                    String papel = t[6].trim();

                    ContenidoAudiovisual contenido = mapa.get(contenidoId);
                    if (contenido instanceof Pelicula pelicula) {
                        pelicula.agregarActor(new Actor(idActor, nombre, apellido, nacionalidad, edad, papel));
                    }
                } catch (NumberFormatException e) {
                    throw new CsvDataException(String.format("Error numérico al parsear actor en línea %d", numLinea), e);
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Fallo al leer archivo de actores", e);
        }
    }

    private void vincularTemporadas(Map<Integer, ContenidoAudiovisual> mapa) {
        if (!Files.exists(archivoTemporadas)) return;

        try (BufferedReader reader = Files.newBufferedReader(archivoTemporadas, StandardCharsets.UTF_8)) {
            reader.readLine();
            String linea;
            int numLinea = 1;

            while ((linea = reader.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;
                String[] t = linea.split(",", -1);
                if (t.length < 6) continue;

                try {
                    int idTemp = Integer.parseInt(t[0].trim());
                    int contenidoId = Integer.parseInt(t[1].trim());
                    int numTemp = Integer.parseInt(t[2].trim());
                    String tituloTemp = t[3].trim();
                    int episodios = Integer.parseInt(t[4].trim());
                    int anio = Integer.parseInt(t[5].trim());

                    ContenidoAudiovisual contenido = mapa.get(contenidoId);
                    if (contenido instanceof SerieTV serie) {
                        serie.agregarTemporada(new Temporada(idTemp, numTemp, tituloTemp, episodios, anio));
                    }
                } catch (NumberFormatException e) {
                    throw new CsvDataException(String.format("Error numérico al parsear temporada en línea %d", numLinea), e);
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Fallo al leer archivo de temporadas", e);
        }
    }

    private void vincularInvestigadores(Map<Integer, ContenidoAudiovisual> mapa) {
        if (!Files.exists(archivoInvestigadores)) return;

        try (BufferedReader reader = Files.newBufferedReader(archivoInvestigadores, StandardCharsets.UTF_8)) {
            reader.readLine();
            String linea;
            int numLinea = 1;

            while ((linea = reader.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;
                String[] t = linea.split(",", -1);
                if (t.length < 6) continue;

                try {
                    int idInv = Integer.parseInt(t[0].trim());
                    int contenidoId = Integer.parseInt(t[1].trim());
                    String rol = t[2].trim().toUpperCase();
                    String nombre = t[3].trim();
                    String especialidad = t[4].trim();
                    String institucion = t[5].trim();

                    ContenidoAudiovisual contenido = mapa.get(contenidoId);
                    if (contenido instanceof Documental doc) {
                        Investigador investigador = new Investigador(idInv, nombre, especialidad, institucion);
                        if ("PRINCIPAL".equals(rol)) {
                            doc.setInvestigadorPrincipal(investigador);
                        } else {
                            doc.agregarColaborador(investigador);
                        }
                    }
                } catch (NumberFormatException e) {
                    throw new CsvDataException(String.format("Error numérico al parsear investigador en línea %d", numLinea), e);
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Fallo al leer archivo de investigadores", e);
        }
    }

    private void escribirContenidosBase(List<ContenidoAudiovisual> contenidos) {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoContenidos, StandardCharsets.UTF_8)) {
            writer.write("id,tipo,titulo,duracion,genero,atributoEspecifico");
            writer.newLine();

            for (ContenidoAudiovisual c : contenidos) {
                String tipo = c instanceof Pelicula ? "PELICULA" : (c instanceof SerieTV ? "SERIETV" : "DOCUMENTAL");
                String atributo = "";
                if (c instanceof Pelicula p) atributo = p.getEstudio();
                else if (c instanceof Documental d) atributo = d.getTema();
                else if (c instanceof SerieTV s) atributo = String.valueOf(s.getCantidadTemporadas());

                writer.write(String.format("%d,%s,%s,%d,%s,%s",
                        c.getId(), tipo, c.getTitulo(), c.getDuracionEnMinutos(), c.getGenero(), atributo));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CsvDataException("Error escribiendo contenidos.csv", e);
        }
    }

    private void escribirActores(List<ContenidoAudiovisual> contenidos) {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoActores, StandardCharsets.UTF_8)) {
            writer.write("id,contenidoId,nombre,apellido,nacionalidad,edad,papel");
            writer.newLine();

            for (ContenidoAudiovisual c : contenidos) {
                if (c instanceof Pelicula p) {
                    for (Actor a : p.getActores()) {
                        writer.write(String.format("%d,%d,%s,%s,%s,%d,%s",
                                a.getId(), p.getId(), a.getNombre(), a.getApellido(), a.getNacionalidad(), a.getEdad(), a.getPapel()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Error escribiendo actores.csv", e);
        }
    }

    private void escribirTemporadas(List<ContenidoAudiovisual> contenidos) {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoTemporadas, StandardCharsets.UTF_8)) {
            writer.write("id,contenidoId,numeroTemporada,tituloTemporada,numeroEpisodios,anioEstreno");
            writer.newLine();

            for (ContenidoAudiovisual c : contenidos) {
                if (c instanceof SerieTV s) {
                    for (Temporada t : s.getTemporadas()) {
                        writer.write(String.format("%d,%d,%d,%s,%d,%d",
                                t.getId(), s.getId(), t.getNumeroTemporada(), t.getTituloTemporada(), t.getNumeroEpisodios(), t.getAnioEstreno()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Error escribiendo temporadas.csv", e);
        }
    }

    private void escribirInvestigadores(List<ContenidoAudiovisual> contenidos) {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoInvestigadores, StandardCharsets.UTF_8)) {
            writer.write("id,contenidoId,tipoRelacion,nombre,especialidad,institucion");
            writer.newLine();

            for (ContenidoAudiovisual c : contenidos) {
                if (c instanceof Documental d) {
                    if (d.getInvestigadorPrincipal().isPresent()) {
                        Investigador inv = d.getInvestigadorPrincipal().get();
                        writer.write(String.format("%d,%d,PRINCIPAL,%s,%s,%s",
                                inv.getId(), d.getId(), inv.getNombre(), inv.getEspecialidad(), inv.getInstitucion()));
                        writer.newLine();
                    }
                    for (Investigador inv : d.getInvestigadoresColaboradores()) {
                        writer.write(String.format("%d,%d,COLABORADOR,%s,%s,%s",
                                inv.getId(), d.getId(), inv.getNombre(), inv.getEspecialidad(), inv.getInstitucion()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new CsvDataException("Error escribiendo investigadores.csv", e);
        }
    }
}
