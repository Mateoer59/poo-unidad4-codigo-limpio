package com.ups.audiovisual.service;

import com.ups.audiovisual.model.ContenidoAudiovisual;
import com.ups.audiovisual.repository.ContenidoRepository;

import java.util.*;

/**
 * Implementación de la lógica de negocio para contenidos audiovisuales.
 * Centraliza la validación de reglas de negocio e interactúa mediante la abstracción ContenidoRepository.
 */
public class GestorContenidoService implements ContenidoService {
    private final ContenidoRepository repository;
    private final List<ContenidoAudiovisual> cache;

    public GestorContenidoService(ContenidoRepository repository) {
        this.repository = Objects.requireNonNull(repository, "El repositorio no puede ser nulo.");
        this.cache = new ArrayList<>(this.repository.cargarTodos());
    }

    @Override
    public List<ContenidoAudiovisual> listarTodos() {
        return Collections.unmodifiableList(cache);
    }

    @Override
    public Optional<ContenidoAudiovisual> buscarPorId(int id) {
        return cache.stream().filter(c -> c.getId() == id).findFirst();
    }

    @Override
    public List<ContenidoAudiovisual> buscarPorTitulo(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return Collections.emptyList();
        }
        String filtro = criterio.trim().toLowerCase();
        return cache.stream()
                .filter(c -> c.getTitulo().toLowerCase().contains(filtro))
                .toList();
    }

    @Override
    public List<ContenidoAudiovisual> filtrarPorTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return Collections.emptyList();
        }
        String tipoBuscado = tipo.trim().toLowerCase();
        return cache.stream()
                .filter(c -> c.getTipo().toLowerCase().contains(tipoBuscado))
                .toList();
    }

    @Override
    public void registrarContenido(ContenidoAudiovisual contenido) {
        Objects.requireNonNull(contenido, "El contenido a registrar no puede ser nulo.");
        boolean idDuplicado = cache.stream().anyMatch(c -> c.getId() == contenido.getId());
        if (idDuplicado) {
            throw new IllegalArgumentException("Ya existe un contenido audiovisual con ID: " + contenido.getId());
        }
        cache.add(contenido);
        repository.guardarTodos(cache);
    }

    @Override
    public void eliminarContenido(int id) {
        boolean removido = cache.removeIf(c -> c.getId() == id);
        if (!removido) {
            throw new NoSuchElementException("No se encontró ningún contenido audiovisual con ID: " + id);
        }
        repository.guardarTodos(cache);
    }

    @Override
    public void sincronizarAlmacenamiento() {
        repository.guardarTodos(cache);
    }

    @Override
    public void recargarDesdeAlmacenamiento() {
        cache.clear();
        cache.addAll(repository.cargarTodos());
    }
}
