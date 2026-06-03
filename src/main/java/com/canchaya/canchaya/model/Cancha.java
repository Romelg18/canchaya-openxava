package com.canchaya.canchaya.model;

import javax.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity
@Getter
@Setter
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @Column(length = 80, nullable = false)
    private String nombre;

    @Required
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList
    private TipoDeporte tipoDeporte;

    @Required
    @Column(length = 120, nullable = false)
    private String ubicacion;

    @Required
    @Column(nullable = false)
    private Integer capacidad;

    @Column(length = 200)
    private String descripcion;

    @Required
    @Column(length = 30, nullable = false)
    private String estado = "Disponible";
}