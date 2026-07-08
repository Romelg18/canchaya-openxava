package com.canchaya.canchaya.model;

import java.time.Duration;
import java.time.LocalDate;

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
import org.openxava.jpa.XPersistence;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Reserva {

    private static final String ESTADO_ACTIVA = "Activa";
    private static final String ESTADO_CANCELADA = "Cancelada";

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
    private String estado = ESTADO_ACTIVA;

    @PrePersist
    @PreUpdate
    private void validarReserva() {
        if (horario == null || cancha == null) {
            return;
        }

        // 1. Validar correspondencia de cancha y horario
        if (horario.getCancha() != null
                && horario.getCancha().getId() != null
                && cancha.getId() != null
                && !horario.getCancha().getId().equals(cancha.getId())) {
            throw new IllegalArgumentException("El horario seleccionado no pertenece a la cancha seleccionada.");
        }

        // 2. Validar disponibilidad: no permitir reserva activa duplicada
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

        // 3. Validar duración máxima por tipo de deporte
        if (horario.getHoraInicio() != null
                && horario.getHoraFin() != null
                && cancha.getTipoDeporte() != null
                && cancha.getTipoDeporte().getNombre() != null) {

            Duration duracion = Duration.between(horario.getHoraInicio(), horario.getHoraFin());
            long minutosReserva = duracion.toMinutes();
            String nombreDeporte = cancha.getTipoDeporte().getNombre();
            validarDuracionPorTipoDeporte(nombreDeporte, minutosReserva);
        }

        // 4. Asignar estado por defecto
        if (estado == null || estado.isBlank()) {
            estado = ESTADO_ACTIVA;
        }
    }

    public void cancelar() {
        if (!estaActiva()) {
            throw new IllegalStateException("La reserva ya está cancelada.");
        }
        this.estado = ESTADO_CANCELADA;
    }

    public boolean estaActiva() {
        return ESTADO_ACTIVA.equalsIgnoreCase(estado);
    }

    public boolean estaDisponibleParaNuevaReserva() {
        return ESTADO_CANCELADA.equalsIgnoreCase(estado);
    }

    public static void validarDuracionPorTipoDeporte(String nombreDeporte, long minutosReserva) {
        if (nombreDeporte == null) {
            return;
        }

        if (nombreDeporte.equalsIgnoreCase("Fútbol")) {
            if (minutosReserva > 120) {
                throw new IllegalArgumentException(
                    "Error: La reserva para Fútbol no puede exceder los 120 minutos. Tiempo intentado: "
                    + minutosReserva + " min."
                );
            }
        } else if (nombreDeporte.equalsIgnoreCase("Básquet")) {
            if (minutosReserva > 180) {
                throw new IllegalArgumentException(
                    "Error: La reserva para Básquet no puede exceder los 180 minutos. Tiempo intentado: "
                    + minutosReserva + " min."
                );
            }
        } else {
            if (minutosReserva > 60) {
                throw new IllegalArgumentException(
                    "Error: Para este deporte estándar, la reserva no puede exceder los 60 minutos."
                );
            }
        }
    }
}