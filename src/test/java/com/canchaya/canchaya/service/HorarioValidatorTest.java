package com.canchaya.canchaya.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class HorarioValidatorTest {

    @Test
    void noDebeAceptarFechaPasada() {
        LocalDate fechaPasada = LocalDate.now().minusDays(1);

        boolean resultado = HorarioValidator.fechaValida(fechaPasada);

        assertFalse(resultado);
    }

    @Test
    void debeAceptarFechaActualOFutura() {
        LocalDate fechaActual = LocalDate.now();

        boolean resultado = HorarioValidator.fechaValida(fechaActual);

        assertTrue(resultado);
    }
    // VL-12: valor límite adicional (frontera superior) — día siguiente a hoy.
    // Junto con noDebeAceptarFechaPasada (VL-10, ayer) y debeAceptarFechaActualOFutura
    // (VL-11, hoy) completa el trío de valores límite de la regla "fecha no anterior a hoy".
    @Test
    void debeAceptarFechaFutura() {
        LocalDate fechaManana = LocalDate.now().plusDays(1);

        boolean resultado = HorarioValidator.fechaValida(fechaManana);

        assertTrue(resultado);
    }

    @Test
    void noDebeAceptarHoraFinAntesDeHoraInicio() {
        LocalTime horaInicio = LocalTime.of(18, 0);
        LocalTime horaFin = LocalTime.of(17, 0);

        boolean resultado = HorarioValidator.rangoHorarioValido(horaInicio, horaFin);

        assertFalse(resultado);
    }

    @Test
    void debeAceptarRangoHorarioCorrecto() {
        LocalTime horaInicio = LocalTime.of(16, 0);
        LocalTime horaFin = LocalTime.of(17, 0);

        boolean resultado = HorarioValidator.rangoHorarioValido(horaInicio, horaFin);

        assertTrue(resultado);
    }
}