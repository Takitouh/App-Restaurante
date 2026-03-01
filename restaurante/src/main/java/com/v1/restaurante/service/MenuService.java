package com.v1.restaurante.service;

import com.v1.restaurante.dto.CategoriaMenuDTO;

import java.util.List;

public interface MenuService {
    List<CategoriaMenuDTO> menuObtenerTodos();
}
