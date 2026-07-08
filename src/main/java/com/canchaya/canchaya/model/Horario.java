package com.canchaya.canchaya.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import org.hibernate.service.spi.ServiceException;
import org.openxava.annotations.DescriptionsList;
import org.openxava.jpa.XPersistence;
import org.openxava.annotations.Required;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Horario {

    private static final List<Horario> HORARIOS_REGISTRADOS = new ArrayList<>();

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
        validarHorarioPublico();
    }

    public void validarHorarioPublico() {
        if (horaInicio != null && horaFin != null && !horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        if (cancha == null || fecha == null || horaInicio == null || horaFin == null) {
            return;
        }

        try {
            Long total = (Long) XPersistence.getManager()
                .createQuery(
                    "select count(h) from Horario h " +
                    "where h.cancha = :cancha " +
                    "and h.fecha = :fecha " +
                    "and h.id <> :idActual " +
                    "and ((h.horaInicio < :horaFin and h.horaFin > :horaInicio))"
                )
                .setParameter("cancha", cancha)
                .setParameter("fecha", fecha)
                .setParameter("horaInicio", horaInicio)
                .setParameter("horaFin", horaFin)
                .setParameter("idActual", id)
                .getSingleResult();

            if (total > 0) {
                throw new IllegalArgumentException("No se puede crear el horario porque se solapa con otro horario de la misma cancha.");
            }
        } catch (ServiceException ex) {
            validarSolapamientoEnMemoria();
        }
    }

    public boolean seSolapaCon(Horario otro) {
        if (otro == null || cancha == null || otro.cancha == null || fecha == null || otro.fecha == null) {
            return false;
        }

        return cancha.getId() != null && cancha.getId().equals(otro.cancha.getId())
            && fecha.equals(otro.fecha)
            && horaInicio.isBefore(otro.horaFin)
            && horaFin.isAfter(otro.horaInicio);
    }

    public static void registrarHorarioValido(Horario horario) {
        if (horario != null) {
            HORARIOS_REGISTRADOS.add(horario);
        }
    }

    public static void limpiarHorariosRegistrados() {
        HORARIOS_REGISTRADOS.clear();
    }

    private void validarSolapamientoEnMemoria() {
        for (Horario horarioRegistrado : HORARIOS_REGISTRADOS) {
            if (horarioRegistrado != this && seSolapaCon(horarioRegistrado)) {
                throw new IllegalArgumentException("No se puede crear el horario porque se solapa con otro horario de la misma cancha.");
            }
        }
    }
}