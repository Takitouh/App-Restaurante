package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.*;
import com.v1.restaurante.entity.*;
import com.v1.restaurante.entity.Venta.VentaEstado;
import com.v1.restaurante.repository.*;
import com.v1.restaurante.service.VentaService;
import com.v1.restaurante.utils.AuthPrincipalWrapper;
import com.v1.restaurante.utils.UserDetailsImpl;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VentaServiceImpl implements VentaService {

    private final IRepositoryVenta ventaRepository;
    private final IRepositoryDetalleVenta detalleVentaRepository;
    private final IRepositoryMesa mesaRepository;
    private final IRepositoryPlato platoRepository;
    private final IRepositoryVendedor repositoryVendedor;
    private final AuthPrincipalWrapper authPrincipalWrapper;

    public VentaServiceImpl(IRepositoryVenta ventaRepository, IRepositoryDetalleVenta detalleVentaRepository, IRepositoryMesa mesaRepository, IRepositoryPlato platoRepository, IRepositoryVendedor repositoryVendedor, AuthPrincipalWrapper authPrincipalWrapper) {
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.mesaRepository = mesaRepository;
        this.platoRepository = platoRepository;
        this.repositoryVendedor = repositoryVendedor;
        this.authPrincipalWrapper = authPrincipalWrapper;
    }

    @Override
    @Transactional
    public OrdenVentaDTO crearOrdenVenta(CrearVentaDTO ventaDTO) {
        log.debug("Buscando mesa con número: {}", ventaDTO.numMesa());
        Optional<Mesa> optionalMesa = mesaRepository.findMesaByNumMesa(ventaDTO.numMesa());

        if (optionalMesa.isEmpty()) {
            log.error("Mesa con número {} no encontrada", ventaDTO.numMesa());
            throw new EntityNotFoundException("Mesa con número " + ventaDTO.numMesa() + " no encontrada.");
        }

        Mesa mesa = optionalMesa.get();
        log.debug("Mesa encontrada, creando venta con estado PENDIENTE");


        UserDetailsImpl userDetails = (UserDetailsImpl) authPrincipalWrapper.getPrincipal();
        Long idUser = userDetails.getIdUser();

        Vendedor vendedor = repositoryVendedor.findVendedorByIdUser(idUser).orElseThrow(() -> new EntityNotFoundException("Vendedor no encontrado para asignarlo en la creacion de la venta, idUser: " + idUser));

        // Crear la venta con estado PENDIENTE
        Venta venta = new Venta();
        venta.setEstado(VentaEstado.PENDIENTE);
        venta.setMesa(mesa);
        venta.setTotal(BigDecimal.ZERO);
        venta.setPropina(BigDecimal.ZERO);
        venta.setVendedor(vendedor);

        ventaRepository.save(venta);

        log.debug("Venta creada con ID: {}", venta.getId());

        CalcularTotalVentaConDetalleVentaDTO resultadoCalculo = calcularDetallesYTotal(ventaDTO.detallesVenta(), ventaDTO.propina());

        List<DetalleVenta> detalles = resultadoCalculo.detalleVentas();
        BigDecimal totalVenta = resultadoCalculo.total();
        BigDecimal subTotal = resultadoCalculo.subTotal();

        for (DetalleVenta detalle : detalles) {
            detalle.setVenta(venta);
            detalleVentaRepository.save(detalle);
        }

        venta.setPropina(ventaDTO.propina());
        venta.setTotal(totalVenta);
        ventaRepository.save(venta);

        log.info("Orden de venta creada con ID: {}, estado: PENDIENTE, total: {}", venta.getId(), totalVenta);

        return new OrdenVentaDTO(venta.getTotal(), venta.getEstado());
    }

    @Override
    @Transactional
    public OrdenVentaDTO confirmarOrdenVenta(Long idVenta) {
        log.debug("Buscando venta con id: {} para confirmar", idVenta);
        Optional<Venta> optionalVenta = ventaRepository.findById(idVenta);

        if (optionalVenta.isEmpty()) {
            log.error("Venta no encontrada con id: {} para confirmar orden.", idVenta);
            throw new EntityNotFoundException("Venta con id " + idVenta + " no encontrada");
        }

        Venta venta = optionalVenta.get();

        if (!venta.getEstado().equals(VentaEstado.PENDIENTE)) {
            log.warn("Intento de confirmar venta {} en estado {} (solo PENDIENTE permite confirmación)", idVenta, venta.getEstado());
            throw new IllegalStateException("Solo se pueden confirmar ventas en estado PENDIENTE");
        }

        venta.setEstado(VentaEstado.COMPLETA);
        ventaRepository.save(venta);

        log.info("Orden de venta {} confirmada. Nuevo estado: COMPLETA", idVenta);

        return new OrdenVentaDTO(venta.getTotal(), venta.getEstado());
    }

    @Override
    @Transactional
    public OrdenVentaDTO editar(EditarVentaDTO ventaDTO, Long id) {
        log.debug("Buscando venta con id: {} para editar", id);
        Optional<Venta> optionalVenta = ventaRepository.findById(id);

        if (optionalVenta.isEmpty()) {
            log.error("Venta no encontrada con id: {} para editar venta", id);
            throw new EntityNotFoundException("Venta con id " + id + " no encontrada");
        }

        Venta venta = optionalVenta.get();

        if (!venta.getEstado().equals(VentaEstado.PENDIENTE)) {
            log.warn("Intento de editar venta {} en estado COMPLETA o CANCELADA (no se permite edición)", id);
            throw new IllegalStateException("No se puede editar una venta completada");
        }

        log.debug("Venta encontrada con estado {}, procediendo con edición", venta.getEstado());

        if (!Objects.equals(ventaDTO.propina(), venta.getPropina())) {
            BigDecimal total = venta.getTotal().subtract(venta.getPropina()).add(ventaDTO.propina());
            venta.setPropina(ventaDTO.propina());
            venta.setTotal(total);
        }

        if (!Objects.equals(ventaDTO.numMesa(), venta.getMesa().getNumMesa())) {
            log.debug("Actualizando número de mesa a: {}", ventaDTO.numMesa());
            Mesa mesa = mesaRepository.findMesaByNumMesa(ventaDTO.numMesa()).orElseThrow(() ->
                    new EntityNotFoundException("Mesa con número " + ventaDTO.numMesa() + " no encontrada o inactiva"));
            venta.setMesa(mesa);
        }

        List<DetalleVenta> detallesExistentes = ventaRepository.findAllDetalleVentaById(venta.getId());
        if (!this.sonIgualDetallesDTOYDetallesEntidad(detallesExistentes, ventaDTO.detallesVenta())) {
            log.debug("Actualizando detalles de venta");

            detalleVentaRepository.deleteAll(detallesExistentes);

            // Crear nuevos detalles
            CalcularTotalVentaConDetalleVentaDTO resultadoCalculo = calcularDetallesYTotal(ventaDTO.detallesVenta(), ventaDTO.propina());

            List<DetalleVenta> nuevosDetalles = resultadoCalculo.detalleVentas();
            BigDecimal totalVenta = resultadoCalculo.total();
            BigDecimal subTotal = resultadoCalculo.subTotal();

            for (DetalleVenta detalle : nuevosDetalles) {
                detalle.setVenta(venta);
                detalleVentaRepository.save(detalle);
            }

            venta.setTotal(totalVenta);
            ventaRepository.save(venta);

            log.info("Venta {} editada correctamente, nuevo total: {}", id, totalVenta);
        } else {
            log.debug("No se encontraron diferencias en los detalles ventas existentes y nuevos, saltando asignacion de detalles ventas.");
        }

        return new OrdenVentaDTO(venta.getTotal(), venta.getEstado());
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.debug("Buscando venta con id: {} para cancelar", id);
        Optional<Venta> optionalVenta = ventaRepository.findById(id);

        if (optionalVenta.isEmpty()) {
            log.error("Venta no encontrada con id: {}", id);
            throw new EntityNotFoundException("Venta con id " + id + " no encontrada");
        }

        Venta venta = optionalVenta.get();
        venta.setEstado(VentaEstado.CANCELADA);
        ventaRepository.save(venta);

        log.info("Venta {} cancelada (borrado lógico)", id);
    }

    @Override
    public List<RespuestaVentaCompletaDTO> obtenerPendientes() {
        log.debug("Obteniendo ventas pendientes");
        List<Venta> ventas = ventaRepository.findAll();

        List<RespuestaVentaCompletaDTO> respuesta = ventas.stream()
                .filter(venta -> venta.getEstado().equals(VentaEstado.PENDIENTE))
                .map(venta -> new RespuestaVentaCompletaDTO(venta.getId(), venta.getTotal(), venta.getPropina(),
                        venta.getCreadoEn(), venta.getMesa().getNumMesa(),
                        // Se obtiene todos los detalle venta de cada venta
                        ventaRepository.findAllDetalleVentaById(venta.getId()).stream()
                                .map(detalleVenta -> {
                                    BigDecimal subTotal = detalleVenta.getPrecioUnitario().multiply(BigDecimal.valueOf(detalleVenta.getCantidad()));
                                    return new RespuestaDetalleVentaDTO(detalleVenta.getId(), detalleVenta.getPlato().getId(), detalleVenta.getPlato().getNombre(), detalleVenta.getCantidad(), subTotal);
                                }).toList()))
                .collect(Collectors.toList());

        log.debug("Se han obtenido {} ventas pendientes", respuesta.size());
        return respuesta;
    }

    @Override
    public RespuestaVentaCompletaDTO obtenerPendiente(Long id) {
        log.debug("Obteniendo venta con ID: {}", id);

        Venta venta = ventaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Venta con id " + id + " no encontrada"));

        if (!venta.getEstado().equals(VentaEstado.PENDIENTE)) {
            throw new IllegalStateException("Se intento obtener una venta con ID:" + id + "y su estado NO es pendiente");
        }

        RespuestaVentaCompletaDTO respuesta = new RespuestaVentaCompletaDTO(venta.getId(), venta.getTotal(), venta.getPropina(), venta.getCreadoEn(), venta.getMesa().getNumMesa(),
                // Se obtiene todos los detalle venta de cada venta
                ventaRepository.findAllDetalleVentaById(venta.getId()).stream()
                        .map(detalleVenta -> {
                            BigDecimal subTotal = detalleVenta.getPrecioUnitario().multiply(BigDecimal.valueOf(detalleVenta.getCantidad()));
                            return new RespuestaDetalleVentaDTO(detalleVenta.getId(), detalleVenta.getPlato().getId(), detalleVenta.getPlato().getNombre(), detalleVenta.getCantidad(), subTotal);
                        }).toList());

        return respuesta;
    }


    @Override
    @Transactional
    public DividirOrdenRespuestaDTO dividirOrden(Long idVentaOriginal, CrearVentaDTO nuevaOrdenDTO) {
        log.debug("Dividiendo venta con id: {}", idVentaOriginal);

        Venta ventaOriginal = ventaRepository.findById(idVentaOriginal)
                .orElseThrow(() -> new EntityNotFoundException("Venta con id " + idVentaOriginal + " no encontrada"));

        if (!ventaOriginal.getEstado().equals(VentaEstado.PENDIENTE)) {
            throw new IllegalStateException("Solo se pueden dividir ventas en estado PENDIENTE");
        }

        if (!Objects.equals(ventaOriginal.getMesa().getNumMesa(), nuevaOrdenDTO.numMesa())) {
            throw new IllegalStateException("La division solo es valida dentro de la misma mesa");
        }

        List<DetalleVenta> detallesOriginales = ventaRepository.findAllDetalleVentaById(ventaOriginal.getId());
        if (detallesOriginales.isEmpty()) {
            throw new IllegalStateException("La venta original no tiene detalles para dividir");
        }

        Map<Long, Integer> cantidadOriginalPorPlato = new HashMap<>();
        for (DetalleVenta detalle : detallesOriginales) {
            Long idPlato = detalle.getPlato().getId();
            cantidadOriginalPorPlato.merge(idPlato, detalle.getCantidad(), Integer::sum);
        }

        Map<Long, Integer> cantidadNuevaPorPlato = new HashMap<>();
        for (CrearDetalleVentaDTO detalleDTO : nuevaOrdenDTO.detallesVenta()) {
            Long idPlato = detalleDTO.idPlato();
            if (!cantidadOriginalPorPlato.containsKey(idPlato)) {
                throw new IllegalStateException("El plato con id " + idPlato + " no existe en la orden original");
            }
            cantidadNuevaPorPlato.merge(idPlato, detalleDTO.cantidad(), Integer::sum);
        }

        for (Map.Entry<Long, Integer> entry : cantidadNuevaPorPlato.entrySet()) {
            int cantidadOriginal = cantidadOriginalPorPlato.getOrDefault(entry.getKey(), 0);
            if (entry.getValue() > cantidadOriginal) {
                throw new IllegalStateException("Cantidad solicitada supera la disponible para el plato " + entry.getKey());
            }
        }

        List<CrearDetalleVentaDTO> detallesRestantes = new ArrayList<>();
        int totalRestante = 0;
        for (Map.Entry<Long, Integer> entry : cantidadOriginalPorPlato.entrySet()) {
            int cantidadNueva = cantidadNuevaPorPlato.getOrDefault(entry.getKey(), 0);
            int restante = entry.getValue() - cantidadNueva;
            if (restante > 0) {
                detallesRestantes.add(new CrearDetalleVentaDTO(entry.getKey(), restante));
                totalRestante += restante;
            }
        }

        if (totalRestante < 1) {
            throw new IllegalStateException("La orden original debe conservar al menos un producto");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authPrincipalWrapper.getPrincipal();
        Long idUser = userDetails.getIdUser();
        Vendedor vendedor = repositoryVendedor.findVendedorByIdUser(idUser)
                .orElseThrow(() -> new EntityNotFoundException("Vendedor no encontrado para dividir la venta, idUser: " + idUser));

        Venta nuevaVenta = new Venta();
        nuevaVenta.setEstado(VentaEstado.PENDIENTE);
        nuevaVenta.setMesa(ventaOriginal.getMesa());
        nuevaVenta.setTotal(BigDecimal.ZERO);
        nuevaVenta.setPropina(BigDecimal.ZERO);
        nuevaVenta.setVendedor(vendedor);
        ventaRepository.save(nuevaVenta);

        CalcularTotalVentaConDetalleVentaDTO resultadoNuevaVenta = calcularDetallesYTotal(
                nuevaOrdenDTO.detallesVenta(),
                nuevaOrdenDTO.propina()
        );

        for (DetalleVenta detalle : resultadoNuevaVenta.detalleVentas()) {
            detalle.setVenta(nuevaVenta);
            detalleVentaRepository.save(detalle);
        }

        nuevaVenta.setPropina(nuevaOrdenDTO.propina());
        nuevaVenta.setTotal(resultadoNuevaVenta.total());
        ventaRepository.save(nuevaVenta);

        detalleVentaRepository.deleteAll(detallesOriginales);

        CalcularTotalVentaConDetalleVentaDTO resultadoVentaOriginal = calcularDetallesYTotal(
                detallesRestantes,
                ventaOriginal.getPropina()
        );

        for (DetalleVenta detalle : resultadoVentaOriginal.detalleVentas()) {
            detalle.setVenta(ventaOriginal);
            detalleVentaRepository.save(detalle);
        }

        ventaOriginal.setTotal(resultadoVentaOriginal.total());
        ventaRepository.save(ventaOriginal);

        return new DividirOrdenRespuestaDTO(
                ventaOriginal.getId(),
                ventaOriginal.getTotal(),
                ventaOriginal.getPropina(),
                nuevaVenta.getId(),
                nuevaVenta.getTotal(),
                nuevaVenta.getPropina()
        );
    }

    private CalcularTotalVentaConDetalleVentaDTO calcularDetallesYTotal(List<CrearDetalleVentaDTO> detallesVenta,
                                                                        BigDecimal propina) {
        List<DetalleVenta> detalles = new java.util.ArrayList<>();
        BigDecimal totalVenta = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CrearDetalleVentaDTO detalleDTO : detallesVenta) {
            Optional<Plato> optionalPlato = platoRepository.findById(detalleDTO.idPlato());

            if (optionalPlato.isEmpty()) {
                throw new EntityNotFoundException("Plato con id " + detalleDTO.idPlato() + " no encontrado");
            }


            Plato plato = optionalPlato.get();

            subtotal = plato.getPrecio().multiply(BigDecimal.valueOf(detalleDTO.cantidad()));

            DetalleVenta detalle = new DetalleVenta();
            detalle.setPlato(plato);
            detalle.setCantidad(detalleDTO.cantidad());
            detalle.setPrecioUnitario(plato.getPrecio());
            detalle.setSubTotal(subtotal);
            detalles.add(detalle);


            totalVenta = totalVenta.add(subtotal);
        }
        totalVenta = totalVenta.add(propina);
        return new CalcularTotalVentaConDetalleVentaDTO(detalles, totalVenta, subtotal);
    }

    private boolean sonIgualDetallesDTOYDetallesEntidad(List<DetalleVenta> detalleVentas, List<CrearDetalleVentaDTO> detalleVentaDTOS) {
        int detalleVentasSize = detalleVentas.size();

        if (detalleVentaDTOS.size() != detalleVentasSize) {
            return false;
        }

        Set<DetalleVentaCantidadYIDPlato> hashSetDetalleVenta = new HashSet<>();
        for (DetalleVenta detalleVenta : detalleVentas) {
            DetalleVentaCantidadYIDPlato detalleVentaEntidad = new DetalleVentaCantidadYIDPlato(detalleVenta.getPlato().getId(), detalleVenta.getCantidad());
            hashSetDetalleVenta.add(detalleVentaEntidad);
        }

        for (int i = 0; i < detalleVentasSize; i++) {
            DetalleVentaCantidadYIDPlato detalleVentaDTO = new DetalleVentaCantidadYIDPlato(detalleVentaDTOS.get(i).idPlato(), detalleVentaDTOS.get(i).cantidad());
            if (hashSetDetalleVenta.contains(detalleVentaDTO)) {
                hashSetDetalleVenta.remove(detalleVentaDTO);
            } else {
                return false;
            }
        }

        return true;
    }
}
