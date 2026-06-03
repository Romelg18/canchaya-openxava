package com.canchaya.canchaya.model;

import javax.persistence.*;
import org.openxava.annotations.*;
import java.time.*;
import lombok.*;

@Entity
@Getter
@Setter
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList
    private Cancha cancha;

    @Required
    @Column(nullable = false)
    private LocalDate fecha;

    @Required
    @Column(nullable = false)
    private LocalTime horaInicio;

    @Required
    @Column(nullable = false)
    private LocalTime horaFin;

    @Required
    @Column(length = 30, nullable = false)
    private String estado = "Disponible";

    @PrePersist
    @PreUpdate
    private void validarHorario() {
        if (horaInicio != null && horaFin != null && !horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
        }
    }
}