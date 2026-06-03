package com.canchaya.canchaya.model;

import javax.persistence.*;
import org.openxava.annotations.*;
import org.openxava.jpa.*;
import java.time.*;
import lombok.*;

@Entity
@Getter
@Setter
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    private Usuario usuario;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    private Cancha cancha;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "fecha, horaInicio, horaFin")
    private Horario horario;

    @Required
    @Column(nullable = false)
    private LocalDate fechaReserva = LocalDate.now();

    @Required
    @Column(length = 30, nullable = false)
    private String estado = "Activa";

    @PrePersist
    @PreUpdate
    private void validarReserva() {
        if (horario == null || cancha == null) {
            return;
        }

        if (horario.getCancha() != null 
                && horario.getCancha().getId() != null 
                && cancha.getId() != null 
                && !horario.getCancha().getId().equals(cancha.getId())) {
            throw new IllegalArgumentException("El horario seleccionado no pertenece a la cancha seleccionada.");
        }

        Long total = (Long) XPersistence.getManager()
            .createQuery(
                "select count(r) from Reserva r " +
                "where r.cancha = :cancha " +
                "and r.horario = :horario " +
                "and r.estado = 'Activa' " +
                "and (:idActual is null or r.id <> :idActual)"
            )
            .setParameter("cancha", cancha)
            .setParameter("horario", horario)
            .setParameter("idActual", id)
            .getSingleResult();

        if (total > 0) {
            throw new IllegalArgumentException("No se puede registrar la reserva porque la cancha ya está ocupada en ese horario.");
        }

        if (estado == null || estado.isBlank()) {
            estado = "Activa";
        }
    }

    public void cancelar() {
        this.estado = "Cancelada";
    }
}