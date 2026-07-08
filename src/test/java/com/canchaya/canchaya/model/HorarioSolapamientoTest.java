package com.canchaya.canchaya.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class HorarioSolapamientoTest {

    @Test
    void rechazaHorariosQueSeSolapanEnLaMismaCancha() {
        Horario.limpiarHorariosRegistrados();

        Cancha cancha = new Cancha();
        cancha.setId(1L);

        Horario horario1 = crearHorario(cancha, LocalTime.of(10, 0), LocalTime.of(12, 0));
        Horario.registrarHorarioValido(horario1);
        Horario horario2 = crearHorario(cancha, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertThrows(IllegalArgumentException.class, horario2::validarHorarioPublico);
    }

    @Test
    void aceptaHorariosContiguosEnLaMismaCancha() {
        Horario.limpiarHorariosRegistrados();

        Cancha cancha = new Cancha();
        cancha.setId(1L);

        Horario horario1 = crearHorario(cancha, LocalTime.of(10, 0), LocalTime.of(12, 0));
        Horario.registrarHorarioValido(horario1);
        Horario horario2 = crearHorario(cancha, LocalTime.of(12, 0), LocalTime.of(14, 0));

        assertDoesNotThrow(horario2::validarHorarioPublico);
    }

    @Test
    void aceptaMismoHorarioEnDistintaCancha() {
        Horario.limpiarHorariosRegistrados();

        Cancha cancha1 = new Cancha();
        cancha1.setId(1L);
        Cancha cancha2 = new Cancha();
        cancha2.setId(2L);

        Horario horario1 = crearHorario(cancha1, LocalTime.of(10, 0), LocalTime.of(12, 0));
        Horario.registrarHorarioValido(horario1);
        Horario horario2 = crearHorario(cancha2, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertDoesNotThrow(horario2::validarHorarioPublico);
    }

    private Horario crearHorario(Cancha cancha, LocalTime horaInicio, LocalTime horaFin) {
        Horario horario = new Horario();
        horario.setCancha(cancha);
        horario.setFecha(LocalDate.of(2026, 7, 8));
        horario.setHoraInicio(horaInicio);
        horario.setHoraFin(horaFin);
        return horario;
    }
}
