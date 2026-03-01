package com.v1.restaurante.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Permiso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String permiso;

    @ManyToMany(mappedBy = "permisos")
    private Set<Rol> roles = new HashSet<>();
}
