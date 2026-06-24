package com.canchaya.canchaya.model;

import java.time.LocalDate;
import java.time.LocalTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import org.openxava.annotations.DescriptionsList;
import org.openxava.annotations.Required;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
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