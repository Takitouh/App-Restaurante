package com.v1.restaurante.service;

import com.v1.restaurante.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PlatoService {
    List<RespuestaPlatoConIDDTO> crear(Set<CrearPlatoDTO> dtoSet, List<MultipartFile> imgs) throws IOException, IllegalArgumentException;

    String editar(Long id, EditarPlatoDTO dto, MultipartFile img) throws IOException;

    Page<RespuestaPlatoConIDDTO> adminObtenerTodos(Pageable pageable);

    Page<RespuestaPlatoConIDDTO> obtenerPorNombreCategoria(Long idCat, Pageable pageable);

    Optional<RespuestaPlatoConIDDTO> obtenerPorNombre(String nombre);

    String eliminar(Long id);

    List<String> obtenerNombresCoincidentes(String coincidencia);
}
