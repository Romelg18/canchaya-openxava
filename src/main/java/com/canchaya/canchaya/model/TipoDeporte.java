package com.canchaya.canchaya.model;

import javax.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity
@Getter
@Setter
public class TipoDeporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @Column(length = 50, nullable = false)
    private String nombre;

    @Column(length = 150)
    private String descripcion;
}