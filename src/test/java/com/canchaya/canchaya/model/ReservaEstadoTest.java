package com.canchaya.canchaya.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservaEstadoTest {

    @Test
    void debeTenerEstadoInicialActivaPorDefecto() {
        Reserva reserva = new Reserva();

        assertEquals("Activa", reserva.getEstado());
    }

    @Test
    void debePasarAEstadoCanceladaAlCancelarUnaReservaActiva() {
        Reserva reserva = new Reserva();

        reserva.cancelar();

        assertEquals("Cancelada", reserva.getEstado());
    }

    @Test
    void debeRechazarCancelarUnaReservaYaCancelada() {
        Reserva reserva = new Reserva();
        reserva.cancelar();

        IllegalStateException exception = assertThrows(IllegalStateException.class, reserva::cancelar);

        assertEquals("La reserva ya está cancelada.", exception.getMessage());
        assertEquals("Cancelada", reserva.getEstado());
    }

    @Test
    void debePermitirUnaNuevaReservaCuandoLaAnteriorFueCancelada() {
        Reserva reservaAnterior = new Reserva();
        reservaAnterior.cancelar();

        Reserva reservaNueva = new Reserva();

        assertTrue(reservaAnterior.estaDisponibleParaNuevaReserva());
        assertTrue(reservaNueva.estaActiva());
    }
}
