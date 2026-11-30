package com.ups.audiovisual.repository;

import com.ups.audiovisual.model.ContenidoAudiovisual;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia para el catálogo audiovisual.
 * Desacopla la lógica de negocio de los mecanismos físicos de almacenamiento (SOLID - DIP/ISP).
 */
public interface ContenidoRepository {
    List<ContenidoAudiovisual> cargarTodos();
    void guardarTodos(List<ContenidoAudiovisual> contenidos);
    Optional<ContenidoAudiovisual> buscarPorId(int id);
    void guardarContenido(ContenidoAudiovisual contenido);
    void eliminarPorId(int id);
}
