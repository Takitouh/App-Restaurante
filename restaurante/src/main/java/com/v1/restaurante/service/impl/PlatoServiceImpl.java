package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.CrearPlatoDTO;
import com.v1.restaurante.dto.EditarPlatoDTO;
import com.v1.restaurante.dto.RespuestaPlatoConIDDTO;
import com.v1.restaurante.entity.Categoria;
import com.v1.restaurante.entity.Plato;
import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;
import com.v1.restaurante.repository.IRepositoryCategoria;
import com.v1.restaurante.repository.IRepositoryPlato;
import com.v1.restaurante.service.ImgService;
import com.v1.restaurante.service.PlatoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PlatoServiceImpl implements PlatoService {

    private final IRepositoryPlato repoPlato;
    private final IRepositoryCategoria repoCategoria;
    private final ImgService imgService;

    public PlatoServiceImpl(IRepositoryPlato repoPlato, IRepositoryCategoria repoCategoria, ImgService imgService) {
        this.repoPlato = repoPlato;
        this.repoCategoria = repoCategoria;
        this.imgService = imgService;
    }

    @Transactional
    @Override
    public List<RespuestaPlatoConIDDTO> crear(Set<CrearPlatoDTO> dtoSet, List<MultipartFile> imgs) throws IOException, IllegalArgumentException {

        // Log inicio
        log.info("Iniciando creación de {} platos", dtoSet != null ? dtoSet.size() : 0);

        if (dtoSet.size() != imgs.size())
            throw new IllegalArgumentException("La cantidad de DTOS e imagenes DEBE ser la misma N° DTO: "
                    + dtoSet.size() + " N° imgs: " + imgs.size());

        // Mapeamos la mayoria de info de los dto a las entidades
        List<Plato> platos = dtoSet.stream().map(dto -> {
            // Buscar categoría por nombre
            Optional<Categoria> optCat = repoCategoria.findById(dto.idCategoria());

            if (optCat.isEmpty()) {
                throw new EntityNotFoundException("Plato con id " + dto.idCategoria() + " no encontrado.");
            }

            if (repoPlato.countByNombre(dto.nombre()) > 0) {
                log.warn("Intento de crear un plato con un nombre existente: {}", dto.nombre());
                throw new EntityAlreadyExists("Intento de crear un plato con un nombre existente: " + dto.nombre());
            }

            Plato p = new Plato();
            p.setNombre(dto.nombre());
            p.setPrecio(dto.precio());
            p.setDescripcion(dto.descripcion());
            p.setActivo(true);
            p.setCategoria(optCat.get());
            return p;
        }).collect(Collectors.toList());

        repoPlato.saveAll(platos);

        Set<String> rutasImgs = imgService.guardarImagenesEnDisco(imgs);

        // Asignamos las rutas de img a cada entidad
        Iterator<String> iterator = rutasImgs.iterator();
        platos = platos.stream().peek(plato -> {
            plato.setRutaImagen(iterator.next());
        }).collect(Collectors.toList());

        repoPlato.saveAll(platos);

        // Log final: listar ids creados
        List<Long> idsCreados = platos.stream().map(Plato::getId).collect(Collectors.toList());
        log.info("Creación finalizada: {} platos creados, ids={}", platos.size(), idsCreados);

        return platos.stream().map(plato -> {
            return new RespuestaPlatoConIDDTO(plato.getId(), plato.getActivo(), plato.getNombre(), plato.getPrecio(),
                    plato.getDescripcion(), plato.getCategoria().getNombre(), plato.getRutaImagen());
        }).collect(Collectors.toList());
    }

    @Override
    public String editar(Long id, EditarPlatoDTO platoDTO, MultipartFile img) throws IOException {
        // Log inicio edición
        log.info("Iniciando edicion de plato id={}", id);

        Optional<Plato> platoEditar = repoPlato.findById(id);
        if (platoEditar.isEmpty()) {
            log.warn("Intento de editar plato con id {} no existente", id);
            throw new EntityNotFoundException("Plato no encontrado");
        }

        Optional<Plato> platoOptional = Optional.ofNullable(repoPlato.findByNombre(platoDTO.nombre()));

        if (platoOptional.isPresent() && !Objects.equals(platoOptional.get().getId(), id)) {
            log.warn("Intento de editar al plato con ID: {} con un nombre existente: {}", id, platoDTO.nombre());
            throw new EntityAlreadyExists("Intento de editar un plato con un nombre existente: " + platoDTO.nombre());

        }

        Plato plato = platoEditar.get();
        log.debug("Plato antes de edicion: Nombre {} - Precio {} - Descripcion {} - Activo {}",
                plato.getNombre(), plato.getPrecio(), plato.getDescripcion(), plato.getActivo());


        plato.setNombre(Objects.equals(platoDTO.nombre(), plato.getNombre()) ? plato.getNombre() : platoDTO.nombre());
        plato.setPrecio(Objects.equals(platoDTO.precio(), plato.getPrecio()) ? plato.getPrecio() : platoDTO.precio());
        plato.setDescripcion(Objects.equals(platoDTO.descripcion(), plato.getDescripcion()) ? plato.getDescripcion() : platoDTO.descripcion());
        plato.setActivo(Objects.equals(platoDTO.activo(), plato.getActivo()) ? plato.getActivo() : platoDTO.activo());

        log.debug("Plato despues de edicion: Nombre {} - Precio {} - Descripcion {} - Activo {}",
                plato.getNombre(), plato.getPrecio(), plato.getDescripcion(), plato.getActivo());

        // Actualizar categoría si se envía nombre y si no son iguales los ID
        if (platoDTO.idCategoria() != null &&
                !Objects.equals(platoDTO.idCategoria(), plato.getCategoria().getId())) {
            Optional<Categoria> nuevaCat = repoCategoria.findById(platoDTO.idCategoria());
            if (nuevaCat.isEmpty()) {
                log.warn("Intento de asociar una categoria con id {} no existente a un plato", platoDTO.idCategoria());
                throw new EntityNotFoundException("Categoria a asociar a un plato no encontrada");
            }
            plato.setCategoria(nuevaCat.get());
            log.debug("Nueva categoria: {} para el plato {} con id {}", nuevaCat.get().getNombre(),
                    plato.getNombre(), plato.getId());
        }

        //Actualizar imagen si se envia
        if (img != null) {
            String rutaImg = imgService.actualizarImagen(img);
            plato.setRutaImagen(rutaImg);
            log.debug("Actualizada imagen del plato {} con id {}", plato.getNombre(), plato.getId());

        }

        repoPlato.save(plato);

        // Log final edición con id
        log.info("Edición finalizada: plato id={} actualizado", plato.getId());
        return "Plato actualizado exitosamente";
    }

    @Override
    public Page<RespuestaPlatoConIDDTO> adminObtenerTodos(Pageable pageable) {
        log.info("Obteniendo todos los platos por administrador.");
        return repoPlato.obtenerTodosPlatos(pageable)
                .map(plato -> new RespuestaPlatoConIDDTO(plato.getId(), plato.getActivo(),
                        plato.getNombre(), plato.getPrecio(), plato.getDescripcion(),
                        plato.getCategoria().getNombre(), plato.getRutaImagen()));
    }

    @Override
    public Page<RespuestaPlatoConIDDTO> obtenerPorNombreCategoria(Long idCat, Pageable pageable) {
        log.info("Obteniendo platos por nombre de categoria.");
        return repoPlato.obtenerPlatosPorNombreCategoria(idCat, pageable)
                .map(plato -> new RespuestaPlatoConIDDTO(
                        plato.getId(),
                        plato.getActivo(),
                        plato.getNombre(),
                        plato.getPrecio(),
                        plato.getDescripcion(),
                        plato.getCategoria().getNombre(),
                        plato.getRutaImagen()
                ))
                ;
    }

    @Override
    public Optional<RespuestaPlatoConIDDTO> obtenerPorNombre(String nombre) {
        Optional<Plato> plato = Optional.ofNullable(repoPlato.findByNombre(nombre));

        if (plato.isEmpty()) {
            return Optional.empty();
        }

        Optional<RespuestaPlatoConIDDTO> dtoRespuesta =
                Optional.of(new RespuestaPlatoConIDDTO(plato.get().getId(), plato.get().getActivo(),
                plato.get().getNombre(), plato.get().getPrecio(), plato.get().getDescripcion(),
                plato.get().getCategoria().getNombre(), plato.get().getRutaImagen()));

        return dtoRespuesta;
    }

    @Override
    public String eliminar(Long id) {
        log.info("Iniciando eliminacion de plato con id: {}", id);
        if (!repoPlato.existsById(id)) {
            log.warn("El plato con id {} no existe", id);
            return "Error: Plato no encontrado";
        }
        repoPlato.deleteById(id);
        log.info("Plato con id {} eliminado exitosamente", id);
        return "Plato eliminado exitosamente";
    }

    @Override
    public List<String> obtenerNombresCoincidentes(String coincidencia) {
        List<String> resultadoCoincidencias = repoPlato.obtenerCoincidenciaNombres(coincidencia);

        return resultadoCoincidencias;
    }
}

