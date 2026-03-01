package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CategoriaMenuDTO;
import com.v1.restaurante.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/get")
    public List<CategoriaMenuDTO> obtenerTodos() {
        return menuService.menuObtenerTodos();
    }
}
