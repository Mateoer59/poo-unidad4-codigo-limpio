package com.ups.audiovisual.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Especialización de divulgación con enfoque temático, investigador líder y colaboradores científicos.
 */
public class Documental extends ContenidoAudiovisual {
    private String tema;
    private Investigador investigadorPrincipal;
    private final List<Investigador> investigadoresColaboradores;

    public Documental(int id, String titulo, int duracionEnMinutos, String genero, String tema) {
        super(id, titulo, duracionEnMinutos, genero);
        this.tema = (tema == null || tema.isBlank()) ? "General" : tema.trim();
        this.investigadoresColaboradores = new ArrayList<>();
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String nuevoTema) {
        this.tema = (nuevoTema == null || nuevoTema.isBlank()) ? "General" : nuevoTema.trim();
    }

    public Optional<Investigador> getInvestigadorPrincipal() {
        return Optional.ofNullable(investigadorPrincipal);
    }

    public void setInvestigadorPrincipal(Investigador principal) {
        this.investigadorPrincipal = principal;
    }

    public void agregarColaborador(Investigador colaborador) {
        if (colaborador == null) {
            throw new IllegalArgumentException("No se puede vincular un colaborador nulo.");
        }
        if (!investigadoresColaboradores.contains(colaborador)) {
            investigadoresColaboradores.add(colaborador);
        }
    }

    public List<Investigador> getInvestigadoresColaboradores() {
        return Collections.unmodifiableList(investigadoresColaboradores);
    }

    @Override
    public String getTipo() {
        return "Documental";
    }

    @Override
    public String obtenerFichaTecnica() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("FICHA TÉCNICA - DOCUMENTAL [%d]\n", getId()))
          .append(String.format("Título:                 %s\n", getTitulo()))
          .append(String.format("Duración:               %d minutos\n", getDuracionEnMinutos()))
          .append(String.format("Género:                 %s\n", getGenero()))
          .append(String.format("Línea temática:         %s\n", tema))
          .append(String.format("Investigador principal: %s\n",
                  investigadorPrincipal != null ? investigadorPrincipal.toString() : "No asignado"))
          .append(String.format("Equipo colaborador (%d):\n", investigadoresColaboradores.size()));

        if (investigadoresColaboradores.isEmpty()) {
            sb.append("  (Sin investigadores colaboradores)\n");
        } else {
            for (Investigador inv : investigadoresColaboradores) {
                sb.append(String.format("  • %s\n", inv.toString()));
            }
        }
        return sb.toString();
    }
}
