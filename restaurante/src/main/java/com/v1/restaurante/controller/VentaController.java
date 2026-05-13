package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CrearVentaDTO;
import com.v1.restaurante.dto.DividirOrdenRespuestaDTO;
import com.v1.restaurante.dto.EditarVentaDTO;
import com.v1.restaurante.dto.OrdenVentaDTO;
import com.v1.restaurante.dto.RespuestaVentaCompletaDTO;
import com.v1.restaurante.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/venta")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @PostMapping("/post")
    public ResponseEntity<String> crearOrdenVenta(@Valid @RequestBody CrearVentaDTO ventaDTO) {
        OrdenVentaDTO respuesta = ventaService.crearOrdenVenta(ventaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Orden de venta creada exitosamente.");
    }

    @PatchMapping("/confirmar/{id}")
    public ResponseEntity<String> confirmarOrdenVenta(@PathVariable Long id) {
        ventaService.confirmarOrdenVenta(id);
        return ResponseEntity.ok("Orden de venta confirmada exitosamente.");
    }

    @PatchMapping("/patch/{id}")
    public ResponseEntity<String> editar(@Valid @RequestBody EditarVentaDTO ventaDTO, @PathVariable Long id) {
        ventaService.editar(ventaDTO, id);
        return ResponseEntity.ok("Orden de venta editada exitosamente.");
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ventaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-ventas-pendientes")
    public ResponseEntity<List<RespuestaVentaCompletaDTO>> obtenerVistaPrevia() {
        List<RespuestaVentaCompletaDTO> respuesta = ventaService.obtenerPendientes();
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/get-venta-pendiente/{id}")
    public ResponseEntity<RespuestaVentaCompletaDTO> obtenerVistaPrevia(@PathVariable Long id) {
        RespuestaVentaCompletaDTO respuesta = ventaService.obtenerPendiente(id);
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/dividir/{id}")
    public ResponseEntity<DividirOrdenRespuestaDTO> dividirOrden(@PathVariable Long id,
                                                                 @Valid @RequestBody CrearVentaDTO nuevaOrdenDTO) {
        DividirOrdenRespuestaDTO respuesta = ventaService.dividirOrden(id, nuevaOrdenDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

}
