package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CrearMesaDTO;
import com.v1.restaurante.dto.EditarMesaDTO;
import com.v1.restaurante.dto.RespuestaMesaDTO;
import com.v1.restaurante.service.MesaService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mesa")
public class MesaController {

    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @PostMapping("/post")
    public ResponseEntity<List<RespuestaMesaDTO>> crear(@Valid @RequestBody List<CrearMesaDTO> mesasDTO) throws BadRequestException {
        List<RespuestaMesaDTO> respuesta = mesaService.crear(mesasDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PatchMapping("/patch/{id}")
    public ResponseEntity<String> editar(@Valid @RequestBody EditarMesaDTO mesaDTO, @PathVariable Long id) {
        String respuesta = mesaService.editar(mesaDTO, id);
        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        mesaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get")
    public Page<RespuestaMesaDTO> obtenerTodos(Pageable pageable) {
        Page<RespuestaMesaDTO> respuesta = mesaService.obtenerTodos(pageable);
        return respuesta;
    }

    @GetMapping("/get-activas")
    public ResponseEntity<List<RespuestaMesaDTO>> obtenerTodos() {
        List<RespuestaMesaDTO> respuesta = mesaService.obtenerActivas();
        return ResponseEntity.ok(respuesta);
    }

}