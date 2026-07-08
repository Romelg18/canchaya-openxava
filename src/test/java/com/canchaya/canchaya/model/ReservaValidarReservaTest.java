package com.canchaya.canchaya.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservaValidarReservaTest {

    @Test
    void debeAplicarLaTablaDeDecisionDeDuracionPorDeporte() {
        List<DecisionCase> casos = List.of(
            new DecisionCase("Fútbol", 60, true),
            new DecisionCase("Fútbol", 120, true),
            new DecisionCase("Fútbol", 121, false),
            new DecisionCase("Fútbol", 180, false),

            new DecisionCase("Básquet", 60, true),
            new DecisionCase("Básquet", 120, true),
            new DecisionCase("Básquet", 180, true),
            new DecisionCase("Básquet", 181, false),

            new DecisionCase("Voleibol", 30, true),
            new DecisionCase("Voleibol", 60, true),
            new DecisionCase("Voleibol", 61, false),
            new DecisionCase("Voleibol", 90, false)
        );

        for (DecisionCase caso : casos) {
            if (caso.aceptada) {
                assertDoesNotThrow(() -> Reserva.validarDuracionPorTipoDeporte(caso.deporte, caso.minutos));
            } else {
                IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Reserva.validarDuracionPorTipoDeporte(caso.deporte, caso.minutos)
                );
                assertTrue(exception.getMessage().contains("no puede exceder"));
            }
        }
    }

    private record DecisionCase(String deporte, long minutos, boolean aceptada) {
    }
}
