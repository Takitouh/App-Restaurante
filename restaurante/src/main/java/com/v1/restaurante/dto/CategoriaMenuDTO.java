package com.v1.restaurante.dto;

import java.util.List;

public record CategoriaMenuDTO(String nombre, List<PlatoMenuDTO> platos) {
}
