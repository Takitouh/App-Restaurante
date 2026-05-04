package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.CategoriaMenuDTO;
import com.v1.restaurante.dto.PlatoMenuDTO;
import com.v1.restaurante.entity.Categoria;
import com.v1.restaurante.entity.Plato;
import com.v1.restaurante.service.CategoriaService;
import com.v1.restaurante.service.MenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service @Slf4j
public class MenuServiceImpl implements MenuService {

    private final CategoriaService categoriaService;

    public MenuServiceImpl(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Override
    public List<CategoriaMenuDTO> menuObtenerTodos() {
        log.info("Obteniendo menu.");
        List<Categoria> categorias = categoriaService.obtenerCategorias();
        log.info("Obtenidas categorias del menu.");
        List<CategoriaMenuDTO> categoriaMenuDTOS = new ArrayList<>();
        for (Categoria categ : categorias) {
            categoriaMenuDTOS.add(new CategoriaMenuDTO(categ.getNombre(), categ.getPlatos().stream().filter(Plato::getActivo).map(
                    p -> {
                        return new PlatoMenuDTO(p.getId(), p.getNombre(), p.getPrecio(), p.getDescripcion(), p.getRutaImagen());
                    }
            ).collect(Collectors.toList())));
        }
        log.info("Retornando categorias con platos.");
        return categoriaMenuDTOS;
    }
}
