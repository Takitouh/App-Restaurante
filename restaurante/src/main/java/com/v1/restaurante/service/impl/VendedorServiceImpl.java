package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.CrearVendedorDTO;
import com.v1.restaurante.dto.EditarVendedorDTO;
import com.v1.restaurante.dto.RespuestaVendedorDTO;
import com.v1.restaurante.entity.Usuario;
import com.v1.restaurante.entity.Vendedor;
import com.v1.restaurante.exceptionhandler.exceptions.VendedorEstadoInvalido;
import com.v1.restaurante.repository.IRepositoryUsuario;
import com.v1.restaurante.repository.IRepositoryVendedor;
import com.v1.restaurante.service.VendedorService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class VendedorServiceImpl implements VendedorService {

    private final IRepositoryVendedor vendedorRepository;
    private final IRepositoryUsuario usuarioRepository;
    private final ServiceUserDetails serviceUserDetails;

    public VendedorServiceImpl(IRepositoryVendedor vendedorRepository, IRepositoryUsuario usuarioRepository, ServiceUserDetails serviceUserDetails) {
        this.vendedorRepository = vendedorRepository;
        this.usuarioRepository = usuarioRepository;
        this.serviceUserDetails = serviceUserDetails;
    }

    @Override
    @Transactional
    public List<RespuestaVendedorDTO> crear(List<CrearVendedorDTO> vendedoresDTO) throws BadRequestException {
        log.debug("Iniciando creación de {} vendedores", vendedoresDTO.size());
        List<RespuestaVendedorDTO> respuesta = new ArrayList<>();

        for (CrearVendedorDTO vendedorDTO : vendedoresDTO) {
            log.debug("Creando vendedor con nombre: {}", vendedorDTO.nombre());

            Optional<Usuario> usuarioOptional = usuarioRepository.obtenerPorNombre(vendedorDTO.nombre());
            Vendedor vendedor = new Vendedor();
            //Revisar si el vendedor no existe para crearlo y si ya existe se re activa
            if (usuarioOptional.isEmpty()) {
                Usuario usuario = serviceUserDetails.createUserDetailsVendedor(vendedorDTO);
                vendedor.setUsuario(usuario);
            } else {

                Usuario usuario = usuarioOptional.get();
                usuario.setEnabled(true);

                vendedor = vendedorRepository.findVendedorByIdUser(usuarioOptional.get().getId()).orElseThrow(() -> new EntityNotFoundException("Vendedor no encontrado con ID Usuario: " + usuarioOptional.get().getId()));
                vendedor.setUsuario(usuario);
                log.debug("Se actualizo el estado de un vendedor a ACTIVO luego de un intento de crear un vendedor con el mismo nombre.");
            }

            vendedor.setEstado(Vendedor.VendedorEstado.valueOf(vendedorDTO.estado()));
            Vendedor vendedorGuardado = vendedorRepository.save(vendedor);

            log.debug("Vendedor creado exitosamente: {} (ID: {})", vendedorGuardado.getUsuario().getNombre(), vendedorGuardado.getId());
            respuesta.add(new RespuestaVendedorDTO(vendedorGuardado.getId(), vendedorGuardado.getUsuario().getNombre(), vendedorGuardado.getEstado().name()));
        }

        log.info("Se han creado {} vendedores correctamente", respuesta.size());
        return respuesta;
    }

    @Override
    @Transactional
    public String editar(EditarVendedorDTO dto, Long idVendedor) {
        log.debug("Buscando vendedor con id: {}", idVendedor);
        Optional<Vendedor> optionalVendedor = vendedorRepository.findById(idVendedor);

        if (optionalVendedor.isEmpty()) {
            log.error("Vendedor no encontrado para edicion con id: {}", idVendedor);
            throw new EntityNotFoundException("Vendedor no encontrado con id: " + idVendedor);
        }

        Vendedor vendedor = optionalVendedor.get();
        Long idUser = vendedor.getUsuario().getId();

        if (vendedor.getEstado().equals(Vendedor.VendedorEstado.ELIMINADO)) {
            log.warn("Cancelando edicion, el estado ELIMINADO no es manejado en edicion.");
            throw new VendedorEstadoInvalido();
        }

        log.debug("Actualizando atributos de vendedor id: {}", idVendedor);

        Usuario usuarioEditado = serviceUserDetails.editUserDetailsVendedor(dto, idUser);

        Vendedor.VendedorEstado estado = Vendedor.VendedorEstado.valueOf(dto.estado());

        if (!vendedor.getEstado().equals(estado)) {
            log.debug("Actualizando estado de vendedor con id {} a {}", vendedor.getId(), estado.name());
            vendedor.setEstado(estado);
        }


        log.info("Vendedor con id: {} editado correctamente", idVendedor);

        return "Vendedor editado correctamente";
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.debug("Buscando vendedor con id: {} para eliminar", id);
        Optional<Vendedor> optionalVendedor = vendedorRepository.findById(id);

        if (optionalVendedor.isEmpty()) {
            log.error("Vendedor no encontrado para eliminacion con id: {}", id);
            throw new EntityNotFoundException("Vendedor no encontrado con id: " + id);
        }

        Vendedor vendedor = optionalVendedor.get();
        Usuario usuario = vendedor.getUsuario();

        usuario.setEnabled(false);
        vendedor.setEstado(Vendedor.VendedorEstado.ELIMINADO);

        usuarioRepository.save(usuario);

        log.info("Vendedor con id: {} actualizado su estado a ELIMINADO", id);
    }

    @Override
    public void revertirEliminacion(Long id) {
        log.debug("Buscando vendedor con id: {} para revertir eliminacion", id);
        Optional<Vendedor> optionalVendedor = vendedorRepository.findById(id);

        if (optionalVendedor.isEmpty()) {
            log.error("Vendedor no encontrado para revertir eliminacion con id: {}", id);
            throw new EntityNotFoundException("Vendedor no encontrado con id: " + id);
        }

        Vendedor vendedor = optionalVendedor.get();
        Usuario usuario = vendedor.getUsuario();

        usuario.setEnabled(true);
        vendedor.setEstado(Vendedor.VendedorEstado.ACTIVO);

        usuarioRepository.save(usuario);

        log.info("Vendedor con id: {} actualizado su estado a ACTIVO", id);
    }

    @Override
    public Page<RespuestaVendedorDTO> obtenerTodosFiltroEstado(Pageable pageable, String estado) {
        log.debug("Obteniendo todos los vendedores activos filtrados por estado: {}", estado);
        Page<Vendedor> vendedores = vendedorRepository.obtenerTodosFiltroEstado(pageable, estado);

        log.info("Se han obtenido {} vendedores filtrados", vendedores.getNumberOfElements());
        return vendedores.map(v -> new RespuestaVendedorDTO(v.getId(), v.getUsuario().getNombre(), v.getEstado().name()));

    }

    @Override
    public Page<RespuestaVendedorDTO> obtenerTodos(Pageable pageable) {
        log.debug("Obteniendo todos los vendedores activos");
        Page<Vendedor> vendedores = vendedorRepository.obtenerTodos(pageable);

        log.info("Se han obtenido {} vendedores activos", vendedores.getNumberOfElements());
        return vendedores.map(v -> new RespuestaVendedorDTO(v.getId(), v.getUsuario().getNombre(), v.getEstado().name()));
    }
}