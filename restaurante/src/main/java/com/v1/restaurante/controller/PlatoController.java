package com.v1.restaurante.controller;

import com.v1.restaurante.dto.CrearPlatoDTO;
import com.v1.restaurante.dto.EditarPlatoDTO;
import com.v1.restaurante.dto.RespuestaPlatoConIDDTO;
import com.v1.restaurante.dto.RespuestaPlatoDTO;
import com.v1.restaurante.service.PlatoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/plato")
public class PlatoController {

    private final PlatoService platoService;

    public PlatoController(PlatoService platoService) {
        this.platoService = platoService;
    }

//    @GetMapping("/get")
//    public Page<RespuestaPlatoConIDDTO> obtenerTodos(Pageable pageable) {
//        return platoService.adminObtenerTodos(pageable);
//    }

    @GetMapping("/busqueda-platos/{nombre}")
    public ResponseEntity<List<String>> busquedaCoincidentePlatoNombre(@PathVariable(value = "nombre") @NotBlank String coincidencia){
        List<String> resultadoCoincidencias = platoService.obtenerNombresCoincidentes(coincidencia);

        return ResponseEntity.ok(resultadoCoincidencias);
    }

    @GetMapping("/get/{nombre}")
    public ResponseEntity<RespuestaPlatoConIDDTO> obtenerPorNombre(@PathVariable(value = "nombre") String nombre){
        Optional<RespuestaPlatoConIDDTO> dtoRespuesta = platoService.obtenerPorNombre(nombre);

        if (dtoRespuesta.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(dtoRespuesta.get());
    }

    @GetMapping("/get")
    public Page<RespuestaPlatoConIDDTO> obtenerPorNombreCategoria(@RequestParam(name = "categoria") Long idCat, Pageable pageable) {
        return platoService.obtenerPorNombreCategoria(idCat, pageable);
    }

    @PostMapping("/post")
    public List<RespuestaPlatoConIDDTO> crear(@RequestPart(value = "platos") @Valid Set<CrearPlatoDTO> dtos,
                                              @RequestPart(value = "imgs") List<MultipartFile> imgs)
            throws IOException, IllegalArgumentException {
        return platoService.crear(dtos, imgs);
    }

    @PatchMapping("/patch/{id}")
    public String editar(@PathVariable Long id, @RequestPart(value = "plato") @NotNull EditarPlatoDTO dto,
                         @RequestPart(value = "img", required = false) MultipartFile img) throws IOException {
        return platoService.editar(id, dto, img);
    }

    @DeleteMapping("/delete/{id}")
    public String eliminar(@PathVariable Long id) {
        return platoService.eliminar(id);
    }
}
