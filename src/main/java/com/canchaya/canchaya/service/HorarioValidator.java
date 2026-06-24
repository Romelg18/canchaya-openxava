package com.canchaya.canchaya.service;

import java.time.LocalDate;
import java.time.LocalTime;

public class HorarioValidator {

    public static boolean fechaValida(LocalDate fecha) {
        return fecha != null && !fecha.isBefore(LocalDate.now());
    }

    public static boolean rangoHorarioValido(LocalTime horaInicio, LocalTime horaFin) {
        return horaInicio != null &&
               horaFin != null &&
               horaFin.isAfter(horaInicio);
    }
}