package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.CrearCategoriaPlatoDTO;
import com.v1.restaurante.dto.EditarCategoriaPlatoDTO;
import com.v1.restaurante.dto.RespuestaCategoriaNombreYExistPlatosDTO;
import com.v1.restaurante.entity.Categoria;
import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;
import com.v1.restaurante.repository.IRepositoryCategoria;
import com.v1.restaurante.service.CategoriaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CategoriaServiceImpl implements CategoriaService {

    private final IRepositoryCategoria repoCategoria;

    public CategoriaServiceImpl(IRepositoryCategoria repoCategoria) {
        this.repoCategoria = repoCategoria;
    }

    @Transactional
    @Override
    public List<RespuestaCategoriaNombreYExistPlatosDTO> crear(List<CrearCategoriaPlatoDTO> dtos) throws EntityAlreadyExists {
        List<Categoria> categoriasLista = new ArrayList<>();
        for (CrearCategoriaPlatoDTO dto : dtos) {
            if (repoCategoria.countByNombre(dto.nombre()) > 1) {
                log.warn("Intento de crear una categoria con un nombre existente: {}", dto.nombre());
                throw new EntityAlreadyExists("Intento de crear una categoria con un nombre existente: " + dto.nombre());
            }

            Categoria categoria = new Categoria();
            categoria.setNombre(dto.nombre());
            categoria.setActivo(dto.activo());
            categoriasLista.add(categoria);
            log.debug("Añadiendo categoria a la lista {}", categoria.getNombre());
        }
        repoCategoria.saveAll(categoriasLista);
        log.info("Creando {} categorias", categoriasLista.size());
        return categoriasLista.stream().map(categ -> {
            return new RespuestaCategoriaNombreYExistPlatosDTO(categ.getId(), categ.getNombre(), false, categ.isActivo());
        }).collect(Collectors.toList());
    }


    @Override
    public String editar(Long id, EditarCategoriaPlatoDTO dto) {
        log.debug("Iniciando actualizacion de categoria con id {}", id);
        Optional<Categoria> categoriaEditar = repoCategoria.findById(id);
        if (categoriaEditar.isEmpty()) {
            log.warn("Categoria con id {} no encontrada.", id);
            throw new EntityNotFoundException("Categoria no encontrada");
        }

        if (repoCategoria.countByNombre(dto.nombre()) > 1) {
            log.warn("Intento de editar una categoria con un nombre existente: {}", dto.nombre());
            throw new EntityAlreadyExists("Intento de crear una categoria con un nombre existente: " + dto.nombre());
        }

        Categoria categoria = categoriaEditar.get();
        String nuevoNombre = (dto.nombre() == null || dto.nombre().isBlank())
                ? categoria.getNombre()
                : dto.nombre();
        categoria.setActivo(dto.activo());
        categoria.setNombre(nuevoNombre);
        repoCategoria.save(categoria);
        log.info("Categoria con id {} actualizada exitosamente.", id);
        return "Categoría actualizada exitosamente";
    }

    @Override
    public RespuestaCategoriaNombreYExistPlatosDTO obtenerUno(Long id) {
        log.info("Obteniendo categoria con id {}", id);
        return repoCategoria.findById(id)
                .map(categoria -> new RespuestaCategoriaNombreYExistPlatosDTO(categoria.getId(), categoria.getNombre(), !categoria.getPlatos().isEmpty(), categoria.isActivo()))
                .orElseThrow(EntityNotFoundException::new);
    }

    @Override
    public List<RespuestaCategoriaNombreYExistPlatosDTO> obtenerTodos() {
        log.info("Obteniendo todas las categorias,");
        return repoCategoria.findAll().stream()
                .map(categoria -> new RespuestaCategoriaNombreYExistPlatosDTO(categoria.getId(),
                        categoria.getNombre(), !categoria.getPlatos().isEmpty(), categoria.isActivo()))
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public String eliminar(Long id) {
        Optional<Categoria> categoriaOptional = repoCategoria.findById(id);
        if (categoriaOptional.isEmpty()) {
            log.warn("Intento de eliminar una categoria no existente, id {}", id);
            throw new EntityNotFoundException("Categoria no existente.");
        }


        if (!categoriaOptional.get().getPlatos().isEmpty()) {
            log.warn("Intento de eliminar la categoria {} con platos asociados.", categoriaOptional.get().getNombre());
        }

        repoCategoria.deleteById(id);
        log.info("Categoria con id {} eliminada exitosamente.", id);
        return "Categoría eliminada exitosamente";
    }

    @Override
    public List<Categoria> obtenerCategorias() {
        return repoCategoria.findAll().stream().filter(Categoria::isActivo).collect(Collectors.toList());
    }
}
