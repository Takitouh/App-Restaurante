package com.v1.restaurante.service;

import com.v1.restaurante.dto.CrearMesaDTO;
import com.v1.restaurante.dto.EditarMesaDTO;
import com.v1.restaurante.dto.RespuestaMesaDTO;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MesaService {
    List<RespuestaMesaDTO> crear(List<CrearMesaDTO> mesasDTO) throws BadRequestException;

    String editar(EditarMesaDTO dto, Long idMesa);

    void eliminar(Long id);

    Page<RespuestaMesaDTO> obtenerTodos(Pageable pageable);

    List<RespuestaMesaDTO> obtenerActivas();
}

