package com.ups.audiovisual.service;

import com.ups.audiovisual.model.ContenidoAudiovisual;

import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones del dominio audiovisual para la gestión de catálogo.
 */
public interface ContenidoService {
    List<ContenidoAudiovisual> listarTodos();
    Optional<ContenidoAudiovisual> buscarPorId(int id);
    List<ContenidoAudiovisual> buscarPorTitulo(String criterio);
    List<ContenidoAudiovisual> filtrarPorTipo(String tipo);
    void registrarContenido(ContenidoAudiovisual contenido);
    void eliminarContenido(int id);
    void sincronizarAlmacenamiento();
    void recargarDesdeAlmacenamiento();
}
