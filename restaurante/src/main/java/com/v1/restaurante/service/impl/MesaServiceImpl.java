package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.CrearMesaDTO;
import com.v1.restaurante.dto.EditarMesaDTO;
import com.v1.restaurante.dto.RespuestaMesaDTO;
import com.v1.restaurante.entity.Mesa;
import com.v1.restaurante.exceptionhandler.exceptions.NumMesaExistenteException;
import com.v1.restaurante.repository.IRepositoryMesa;
import com.v1.restaurante.service.MesaService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class MesaServiceImpl implements MesaService {

    private final IRepositoryMesa mesaRepository;

    public MesaServiceImpl(IRepositoryMesa mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    @Override
    @Transactional
    public List<RespuestaMesaDTO> crear(List<CrearMesaDTO> mesasDTO) throws BadRequestException {

        this.validarNumMesa(mesasDTO);

        List<Mesa> mesas = new ArrayList<>();

        for (CrearMesaDTO dto : mesasDTO) {
            Mesa mesa = new Mesa();
            mesa.setNumMesa(dto.numMesa());
            mesa.setActivo(true);
            mesas.add(mesa);
        }

        List<Mesa> mesasGuardadas = mesaRepository.saveAll(mesas);

        List<RespuestaMesaDTO> respuesta = new ArrayList<>();
        for (Mesa mesa : mesasGuardadas) {
            respuesta.add(new RespuestaMesaDTO(mesa.getId(), mesa.getNumMesa(), mesa.isActivo()));
        }

        return respuesta;
    }

    @Override
    @Transactional
    public String editar(EditarMesaDTO dto, Long idMesa) {
        Optional<Mesa> optionalMesa = mesaRepository.findById(idMesa);

        if (optionalMesa.isEmpty()) {
            throw new RuntimeException("Mesa no encontrada con id: " + idMesa);
        }

        validarNumMesa(idMesa, dto.numMesa());

        Mesa mesa = optionalMesa.get();

        mesa.setNumMesa(!Objects.equals(mesa.getNumMesa(), dto.numMesa()) ? dto.numMesa() : mesa.getNumMesa());
        mesa.setActivo(mesa.isActivo() != dto.activo() ? dto.activo() : mesa.isActivo());

        mesaRepository.save(mesa);

        return "Mesa editada correctamente";
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Optional<Mesa> optionalMesa = mesaRepository.findById(id);

        if (optionalMesa.isEmpty()) {
            throw new RuntimeException("Mesa no encontrada con id: " + id);
        }

        mesaRepository.deleteById(id);

    }

    @Override
    public Page<RespuestaMesaDTO> obtenerTodos(Pageable pageable) {
        Page<Mesa> mesas = mesaRepository.obtenerTodasMesas(pageable);

        Page<RespuestaMesaDTO> respuesta = mesas
                .map(mesa -> new RespuestaMesaDTO(mesa.getId(), mesa.getNumMesa(), mesa.isActivo()));

        log.info("Se han obtenido {} mesas", respuesta.getNumberOfElements());

        return respuesta;
    }

    @Override
    public List<RespuestaMesaDTO> obtenerActivas() {
        List<Mesa> mesas = mesaRepository.findMesaByActivoTrue();

        List<RespuestaMesaDTO> respuesta = mesas.stream()
                .map(mesa -> new RespuestaMesaDTO(mesa.getId(), mesa.getNumMesa(), mesa.isActivo())).toList();

        log.debug("Se han obtenido {} mesas activas", mesas.size());
        return respuesta;
    }


    private void validarNumMesa(List<CrearMesaDTO> dtos) {
        // Validar unicidad de numero de mesa
        Set<String> setNumMesas = new HashSet<>();
        for (CrearMesaDTO dto : dtos) {
            if (mesaRepository.countByNumMesa(dto.numMesa()) > 0) {
                log.error("Numero de mesa duplicado en la lista para crear mesas, ya pertenece a una mesa existente, NumMesa:{}", dto.numMesa());
                throw new NumMesaExistenteException(dto.numMesa());
            }

            if (setNumMesas.contains(dto.numMesa())) {
                log.error("Numero de mesa duplicado en la lista para crear mesas, numero duplicado: {}. Contenido del hashset: {}", dto.numMesa(), setNumMesas.toString());
                throw new NumMesaExistenteException(dto.numMesa());
            } else {
                setNumMesas.add(dto.numMesa());
            }
        }
    }

    private void validarNumMesa(Long idMesa, String numMesa) {
        Optional<Mesa> optionalMesa = mesaRepository.findMesaByNumMesa(numMesa);
        if (optionalMesa.isPresent() && !Objects.equals(optionalMesa.get().getId(), idMesa)) {
            log.error("Numero de mesa duplicado en la lista para crear mesas, ya pertenece a una mesa existente, NumMesa:{}", numMesa);
            throw new NumMesaExistenteException(numMesa);
        }
    }
}



