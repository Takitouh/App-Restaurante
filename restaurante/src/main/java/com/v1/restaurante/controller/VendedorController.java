package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CrearVendedorDTO;
import com.v1.restaurante.dto.EditarVendedorDTO;
import com.v1.restaurante.dto.RespuestaVendedorDTO;
import com.v1.restaurante.service.VendedorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/vendedor")
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    @PostMapping("/post")
    public ResponseEntity<List<RespuestaVendedorDTO>> crear(@Valid @RequestBody List<CrearVendedorDTO> vendedoresDTO) throws BadRequestException {
        List<RespuestaVendedorDTO> respuesta = vendedorService.crear(vendedoresDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PatchMapping("/patch/{id}")
    public ResponseEntity<String> editar(@Valid @RequestBody EditarVendedorDTO vendedorDTO, @PathVariable Long id) {
        String respuesta = vendedorService.editar(vendedorDTO, id);
        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/revertir-eliminacion/{id}")
    public ResponseEntity<Void> revertirEliminacion(@PathVariable Long id) {
        vendedorService.revertirEliminacion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get")
    public ResponseEntity<Page<RespuestaVendedorDTO>> obtenerTodos(Pageable pageable, @RequestParam(name = "estado") String estado) {
        Page<RespuestaVendedorDTO> respuesta;

        if (estado.equals("TODOS")) {
            respuesta = vendedorService.obtenerTodos(pageable);
        } else{
            respuesta = vendedorService.obtenerTodosFiltroEstado(pageable, estado);
        }
        return ResponseEntity.ok(respuesta);
    }


}
