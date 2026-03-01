package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CrearCategoriaPlatoDTO;
import com.v1.restaurante.dto.EditarCategoriaPlatoDTO;
import com.v1.restaurante.dto.RespuestaCategoriaNombreYExistPlatosDTO;
import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;
import com.v1.restaurante.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categoria-plato")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/get/{id}")
    public RespuestaCategoriaNombreYExistPlatosDTO obtenerUno(@PathVariable Long id) {
        return categoriaService.obtenerUno(id);
    }

    @GetMapping("/get")
    public ResponseEntity<List<RespuestaCategoriaNombreYExistPlatosDTO>> obtenerTodos() {
        return new ResponseEntity<>(categoriaService.obtenerTodos(), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<List<RespuestaCategoriaNombreYExistPlatosDTO>> crear(@RequestBody @Valid List<CrearCategoriaPlatoDTO> dtos) throws EntityAlreadyExists {
        return new ResponseEntity<>(categoriaService.crear(dtos), HttpStatus.CREATED);
    }

    @PatchMapping("/patch/{id}")
    public ResponseEntity<String> editar(@PathVariable Long id, @RequestBody EditarCategoriaPlatoDTO dto) {
        return new ResponseEntity<>(categoriaService.editar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        return new ResponseEntity<>(categoriaService.eliminar(id), HttpStatus.NO_CONTENT);
    }
}
