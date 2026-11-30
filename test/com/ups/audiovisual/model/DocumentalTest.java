package com.ups.audiovisual.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Entidad Documental y Vinculación Científica")
class DocumentalTest {
    private Documental documental;
    private Investigador principal;
    private Investigador colaborador;

    @BeforeEach
    void setUp() {
        documental = new Documental(30, "Our Planet", 50, "Naturaleza", "Biodiversidad y Clima");
        principal = new Investigador(1, "David Attenborough", "Historia Natural", "BBC Natural History");
        colaborador = new Investigador(2, "Alastair Fothergill", "Producción Científica", "Silverback Films");
    }

    @Test
    @DisplayName("Debe gestionar investigador principal de forma opcional")
    void debeGestionarInvestigadorPrincipal() {
        assertTrue(documental.getInvestigadorPrincipal().isEmpty());

        documental.setInvestigadorPrincipal(principal);
        assertTrue(documental.getInvestigadorPrincipal().isPresent());
        assertEquals("David Attenborough", documental.getInvestigadorPrincipal().get().getNombre());
    }

    @Test
    @DisplayName("Debe agregar colaboradores sin permitir duplicados")
    void debeAgregarColaboradoresSinDuplicados() {
        documental.agregarColaborador(colaborador);
        documental.agregarColaborador(colaborador);

        assertEquals(1, documental.getInvestigadoresColaboradores().size());
        assertTrue(documental.getInvestigadoresColaboradores().contains(colaborador));
    }

    @Test
    @DisplayName("Debe fallar al agregar colaborador nulo")
    void debeFallarConColaboradorNulo() {
        assertThrows(IllegalArgumentException.class, () -> documental.agregarColaborador(null));
    }
}
