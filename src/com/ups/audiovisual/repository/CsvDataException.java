package com.ups.audiovisual.repository;

/**
 * Excepción lanzada al encontrar inconsistencias de formato, parseo o persistencia en archivos CSV.
 */
public class CsvDataException extends RuntimeException {
    public CsvDataException(String mensaje) {
        super(mensaje);
    }

    public CsvDataException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
