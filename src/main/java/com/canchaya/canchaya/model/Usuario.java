package com.canchaya.canchaya.model;

import javax.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Required
    @Column(length = 80, nullable = false)
    private String nombre;

    @Required
    @Column(length = 100, nullable = false)
    private String correo;

    @Required
    @Column(length = 20, nullable = false)
    private String telefono;
}