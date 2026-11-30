package com.ups.audiovisual.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Especialización cinematográfica con estudio de producción y lista de actores en agregación.
 */
public class Pelicula extends ContenidoAudiovisual {
    private String estudio;
    private final List<Actor> actores;

    public Pelicula(int id, String titulo, int duracionEnMinutos, String genero, String estudio) {
        super(id, titulo, duracionEnMinutos, genero);
        this.estudio = (estudio == null || estudio.isBlank()) ? "Independiente" : estudio.trim();
        this.actores = new ArrayList<>();
    }

    public String getEstudio() {
        return estudio;
    }

    public void setEstudio(String nuevoEstudio) {
        this.estudio = (nuevoEstudio == null || nuevoEstudio.isBlank()) ? "Independiente" : nuevoEstudio.trim();
    }

    public void agregarActor(Actor actor) {
        if (actor == null) {
            throw new IllegalArgumentException("No se puede agregar una referencia de actor nula.");
        }
        if (!actores.contains(actor)) {
            actores.add(actor);
        }
    }

    public boolean removerActor(int idActor) {
        return actores.removeIf(a -> a.getId() == idActor);
    }

    public List<Actor> getActores() {
        return Collections.unmodifiableList(actores);
    }

    @Override
    public String getTipo() {
        return "Película";
    }

    @Override
    public String obtenerFichaTecnica() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("FICHA TÉCNICA - PELÍCULA [%d]\n", getId()))
          .append(String.format("Título:   %s\n", getTitulo()))
          .append(String.format("Duración: %d minutos\n", getDuracionEnMinutos()))
          .append(String.format("Género:   %s\n", getGenero()))
          .append(String.format("Estudio:  %s\n", estudio))
          .append(String.format("Elenco (%d actores):\n", actores.size()));

        if (actores.isEmpty()) {
            sb.append("  (Sin actores registrados)\n");
        } else {
            for (Actor a : actores) {
                sb.append(String.format("  • %s\n", a.toString()));
            }
        }
        return sb.toString();
    }
}
