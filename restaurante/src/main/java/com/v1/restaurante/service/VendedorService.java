package com.v1.restaurante.service;

import com.v1.restaurante.dto.CrearVendedorDTO;
import com.v1.restaurante.dto.EditarVendedorDTO;
import com.v1.restaurante.dto.RespuestaVendedorDTO;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VendedorService {

    List<RespuestaVendedorDTO> crear(List<CrearVendedorDTO> vendedoresDTO) throws BadRequestException;


    String editar(EditarVendedorDTO dto, Long idVendedor);

    void eliminar(Long id);

    void revertirEliminacion(Long id);

    Page<RespuestaVendedorDTO> obtenerTodosFiltroEstado(Pageable pageable, String estado);

    Page<RespuestaVendedorDTO> obtenerTodos(Pageable pageable);
}
