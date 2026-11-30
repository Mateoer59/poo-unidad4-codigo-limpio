package com.ups.audiovisual.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Especialización serial que modela producciones episódicas organizadas por temporadas (composición).
 */
public class SerieTV extends ContenidoAudiovisual {
    private final List<Temporada> temporadas;

    public SerieTV(int id, String titulo, int duracionPromedioEpisodio, String genero) {
        super(id, titulo, duracionPromedioEpisodio, genero);
        this.temporadas = new ArrayList<>();
    }

    public void agregarTemporada(Temporada temporada) {
        if (temporada == null) {
            throw new IllegalArgumentException("No se puede vincular una temporada nula.");
        }
        boolean yaExiste = temporadas.stream().anyMatch(t -> t.getNumeroTemporada() == temporada.getNumeroTemporada());
        if (yaExiste) {
            throw new IllegalArgumentException("Ya existe la temporada número " + temporada.getNumeroTemporada());
        }
        temporadas.add(temporada);
    }

    public List<Temporada> getTemporadas() {
        return Collections.unmodifiableList(temporadas);
    }

    public int getCantidadTemporadas() {
        return temporadas.size();
    }

    public int obtenerTotalEpisodios() {
        return temporadas.stream().mapToInt(Temporada::getNumeroEpisodios).sum();
    }

    @Override
    public String getTipo() {
        return "Serie de TV";
    }

    @Override
    public String obtenerFichaTecnica() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("FICHA TÉCNICA - SERIE DE TV [%d]\n", getId()))
          .append(String.format("Título:              %s\n", getTitulo()))
          .append(String.format("Duración promedio:   %d min/episodio\n", getDuracionEnMinutos()))
          .append(String.format("Género:              %s\n", getGenero()))
          .append(String.format("Temporadas activas:  %d\n", temporadas.size()))
          .append(String.format("Total de episodios:  %d\n", obtenerTotalEpisodios()))
          .append("Estructura de temporadas:\n");

        if (temporadas.isEmpty()) {
            sb.append("  (Sin temporadas registradas)\n");
        } else {
            for (Temporada t : temporadas) {
                sb.append(String.format("  • %s\n", t.toString()));
            }
        }
        return sb.toString();
    }
}
