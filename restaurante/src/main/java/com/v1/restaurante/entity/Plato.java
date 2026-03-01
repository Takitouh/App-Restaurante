package com.v1.restaurante.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Plato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;
    private BigDecimal precio;
    private String descripcion;
    private Boolean activo;
    private String rutaImagen;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
}
