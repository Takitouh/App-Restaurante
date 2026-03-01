package com.v1.restaurante.service;

import com.v1.restaurante.dto.*;
import com.v1.restaurante.entity.Categoria;
import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;

import java.util.List;

public interface CategoriaService {
    List<RespuestaCategoriaNombreYExistPlatosDTO> crear(List<CrearCategoriaPlatoDTO> dto) throws EntityAlreadyExists;
    String editar(Long id, EditarCategoriaPlatoDTO dto);
    RespuestaCategoriaNombreYExistPlatosDTO obtenerUno(Long id);
    List<RespuestaCategoriaNombreYExistPlatosDTO> obtenerTodos();
    String eliminar(Long id);
    List<Categoria> obtenerCategorias();
}
