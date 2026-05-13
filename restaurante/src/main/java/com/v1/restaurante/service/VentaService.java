package com.v1.restaurante.service;

import com.v1.restaurante.dto.CrearVentaDTO;
import com.v1.restaurante.dto.EditarVentaDTO;
import com.v1.restaurante.dto.OrdenVentaDTO;
import com.v1.restaurante.dto.RespuestaVentaCompletaDTO;
import com.v1.restaurante.dto.DividirOrdenRespuestaDTO;

import java.util.List;

public interface VentaService {
    OrdenVentaDTO crearOrdenVenta(CrearVentaDTO ventaDTO);

    OrdenVentaDTO confirmarOrdenVenta(Long idVenta);

    OrdenVentaDTO editar(EditarVentaDTO ventaDTO, Long id);

    void eliminar(Long id);

    List<RespuestaVentaCompletaDTO> obtenerPendientes();

    RespuestaVentaCompletaDTO obtenerPendiente(Long id);

    DividirOrdenRespuestaDTO dividirOrden(Long idVentaOriginal, CrearVentaDTO nuevaOrdenDTO);

}
