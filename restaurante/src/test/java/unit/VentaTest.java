package unit;

import builders.TestDataBuilder;
import com.v1.restaurante.dto.CrearVentaDTO;
import com.v1.restaurante.dto.EditarVentaDTO;
import com.v1.restaurante.dto.OrdenVentaDTO;
import com.v1.restaurante.entity.*;
import com.v1.restaurante.repository.*;
import com.v1.restaurante.service.impl.VentaServiceImpl;
import com.v1.restaurante.utils.AuthPrincipalWrapper;
import com.v1.restaurante.utils.UserDetailsImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VentaTest {

    @Mock
    private IRepositoryVenta repositoryVenta;

    @Mock
    private IRepositoryDetalleVenta detalleVentaRepository;

    @Mock
    private IRepositoryMesa mesaRepository;

    @Mock
    private IRepositoryPlato platoRepository;

    @Mock
    private IRepositoryVendedor repositoryVendedor;

    @Mock
    private AuthPrincipalWrapper authPrincipalWrapper;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Mesa mesa;
    private Vendedor vendedor;
    private UserDetails userDetails;


    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        mesa = TestDataBuilder.crearMesa(1L, "1", true);
        vendedor = TestDataBuilder.crearVendedor(1L, usuario, Vendedor.VendedorEstado.ACTIVO);

        userDetails = new UserDetailsImpl(1L, "vendedor", null,
                true, true, true, true, null);
    }

    @Test
    @DisplayName("Debe crear la orden cuando recibe un CrearVentaDTO valido")
    void debeCrearOrdenVenta_cuandoRecibeCrearVentaDTO() {
        /*
        5 pizzas de 1000, mas 2 hot dogs de 250, mas 500 de propina.
        */
        CrearVentaDTO crearVentaDTO = TestDataBuilder.crearVentaDTO("1", BigDecimal.valueOf(500),
                List.of(TestDataBuilder.crearDetalleVentaDTO(1L, 5), TestDataBuilder.crearDetalleVentaDTO(2L, 2)));

        Plato plato1 = TestDataBuilder.crearPlato("Pizza", BigDecimal.valueOf(1000));
        Plato plato2 = TestDataBuilder.crearPlato("Hot dog", BigDecimal.valueOf(250));
        Venta venta = new Venta();
        DetalleVenta detalleVenta = new DetalleVenta();

        when(mesaRepository.findMesaByNumMesa(anyString())).thenReturn(Optional.of(mesa));
        when(repositoryVendedor.findVendedorByIdUser(anyLong())).thenReturn(Optional.of(vendedor));
        when(detalleVentaRepository.save(any(DetalleVenta.class))).thenReturn(detalleVenta);
        when(repositoryVenta.save(any(Venta.class))).thenReturn(venta);
        when(platoRepository.findById(1L)).thenReturn(Optional.of(plato1));
        when(platoRepository.findById(2L)).thenReturn(Optional.of(plato2));
        when(authPrincipalWrapper.getPrincipal()).thenReturn(userDetails);

        OrdenVentaDTO ordenVentaDTO = ventaService.crearOrdenVenta(crearVentaDTO);

        verify(authPrincipalWrapper, times(1)).getPrincipal();

        Assertions.assertNotNull(ordenVentaDTO);
        Assertions.assertEquals(Venta.VentaEstado.PENDIENTE, ordenVentaDTO.estado());
        Assertions.assertEquals(BigDecimal.valueOf(6000), ordenVentaDTO.total());
    }

    @Test
    @DisplayName("Debe editar la orden con el id indicado y el DTO recibido")
    void debeEditarOrdenVenta_conElIdIndicado_yElDTORecibido() {
        Venta venta = new Venta(1L, BigDecimal.valueOf(6000), BigDecimal.valueOf(1000), null, Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        EditarVentaDTO editarVentaDTO = TestDataBuilder.crearEditarVentaDTO("2", BigDecimal.valueOf(300),
                List.of(TestDataBuilder.crearDetalleVentaDTO(1L, 1), TestDataBuilder.crearDetalleVentaDTO(2L, 2)));

        Plato plato1 = TestDataBuilder.crearPlato("Pizza", BigDecimal.valueOf(1000));
        Plato plato2 = TestDataBuilder.crearPlato("Hot dog", BigDecimal.valueOf(250));
        DetalleVenta detalleVenta = new DetalleVenta();


        when(repositoryVenta.save(any(Venta.class))).thenReturn(venta);
        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(venta));

        when(mesaRepository.findMesaByNumMesa(anyString())).thenReturn(Optional.of(mesa));
        when(detalleVentaRepository.save(any(DetalleVenta.class))).thenReturn(detalleVenta);



        when(platoRepository.findById(1L)).thenReturn(Optional.of(plato1));
        when(platoRepository.findById(2L)).thenReturn(Optional.of(plato2));

        OrdenVentaDTO ordenVentaDTO = ventaService.editar(editarVentaDTO, 1L);


        Assertions.assertNotNull(ordenVentaDTO);

        Assertions.assertEquals(Venta.VentaEstado.PENDIENTE, ordenVentaDTO.estado());
        Assertions.assertEquals(BigDecimal.valueOf(1800), ordenVentaDTO.total());
    }

    @Test
    @DisplayName("Debe confirmar la orden cuando recibe un id valido")
    void debeConfirmarOrdenVenta_cuandoRecibeIdVenta() {
        Venta venta = TestDataBuilder.crearVenta(1L, BigDecimal.valueOf(1000), Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(venta));
        when(repositoryVenta.save(any(Venta.class))).thenReturn(venta);

        OrdenVentaDTO ordenVentaDTO = ventaService.confirmarOrdenVenta(1L);

        verify(repositoryVenta, times(1)).findById(1L);
        Assertions.assertNotNull(ordenVentaDTO);
        Assertions.assertEquals(Venta.VentaEstado.COMPLETA, ordenVentaDTO.estado());
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException cuando intenta confirmar una orden ya completada")
    void debeLanzarIllegalState_cuandoConfirmaOrdenYaCompletada() {
        Venta venta = TestDataBuilder.crearVenta(1L, BigDecimal.valueOf(1000), Venta.VentaEstado.COMPLETA, mesa, vendedor);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(venta));

        Assertions.assertThrows(IllegalStateException.class, () -> ventaService.confirmarOrdenVenta(1L));
    }

    @Test
    @DisplayName("Debe fallar si la nueva venta incluye platos que no existen en la orden original")
    void debeFallarSiNuevaVentaIncluyePlatosNoExistentes() {
        Venta ventaOriginal = new Venta(1L, BigDecimal.ZERO, BigDecimal.ZERO, null, Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        Plato plato1 = new Plato(1L, "Pizza", BigDecimal.valueOf(1000), "Desc", true, "ruta/imagen.webp", null);
        Plato plato2 = new Plato(2L, "Hot dog", BigDecimal.valueOf(250), "Desc", true, "ruta/imagen.webp", null);

        DetalleVenta detalle1 = new DetalleVenta(1L, 2, plato1.getPrecio(), BigDecimal.valueOf(2000), ventaOriginal, plato1);
        DetalleVenta detalle2 = new DetalleVenta(2L, 1, plato2.getPrecio(), BigDecimal.valueOf(250), ventaOriginal, plato2);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(ventaOriginal));
        when(repositoryVenta.findAllDetalleVentaById(1L)).thenReturn(List.of(detalle1, detalle2));

        CrearVentaDTO nuevaOrdenDTO = TestDataBuilder.crearVentaDTO("1", BigDecimal.ZERO,
                List.of(TestDataBuilder.crearDetalleVentaDTO(3L, 1)));

        Assertions.assertThrows(IllegalStateException.class, () -> ventaService.dividirOrden(1L, nuevaOrdenDTO));
    }

    @Test
    @DisplayName("Debe fallar si la nueva venta supera las cantidades disponibles de la orden original")
    void debeFallarSiNuevaVentaSuperaCantidadesDisponibles() {
        Venta ventaOriginal = new Venta(1L, BigDecimal.ZERO, BigDecimal.ZERO, null, Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        Plato plato1 = new Plato(1L, "Pizza", BigDecimal.valueOf(1000), "Desc", true, "ruta/imagen.webp", null);

        DetalleVenta detalle1 = new DetalleVenta(1L, 2, plato1.getPrecio(), BigDecimal.valueOf(2000), ventaOriginal, plato1);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(ventaOriginal));
        when(repositoryVenta.findAllDetalleVentaById(1L)).thenReturn(List.of(detalle1));

        CrearVentaDTO nuevaOrdenDTO = TestDataBuilder.crearVentaDTO("1", BigDecimal.ZERO,
                List.of(TestDataBuilder.crearDetalleVentaDTO(1L, 5)));

        Assertions.assertThrows(IllegalStateException.class, () -> ventaService.dividirOrden(1L, nuevaOrdenDTO));
    }

    @Test
    @DisplayName("Debe dividir la orden conservando las cantidades totales de platos")
    void debeDividirOrdenConservandoCantidadesTotales() {
        Venta ventaOriginal = new Venta(1L, BigDecimal.ZERO, BigDecimal.valueOf(100), null, Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        Plato plato1 = new Plato(1L, "Pizza", BigDecimal.valueOf(1000), "Desc", true, "ruta/imagen.webp", null);
        Plato plato2 = new Plato(2L, "Hot dog", BigDecimal.valueOf(500), "Desc", true, "ruta/imagen.webp", null);

        DetalleVenta detalle1 = new DetalleVenta(1L, 3, plato1.getPrecio(), BigDecimal.valueOf(3000), ventaOriginal, plato1);
        DetalleVenta detalle2 = new DetalleVenta(2L, 2, plato2.getPrecio(), BigDecimal.valueOf(1000), ventaOriginal, plato2);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(ventaOriginal));
        when(repositoryVenta.findAllDetalleVentaById(1L)).thenReturn(List.of(detalle1, detalle2));
        when(authPrincipalWrapper.getPrincipal()).thenReturn(userDetails);
        when(repositoryVendedor.findVendedorByIdUser(anyLong())).thenReturn(Optional.of(vendedor));
        when(repositoryVenta.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(detalleVentaRepository.save(any(DetalleVenta.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(platoRepository.findById(1L)).thenReturn(Optional.of(plato1));
        when(platoRepository.findById(2L)).thenReturn(Optional.of(plato2));

        CrearVentaDTO nuevaOrdenDTO = TestDataBuilder.crearVentaDTO("1", BigDecimal.valueOf(200),
                List.of(TestDataBuilder.crearDetalleVentaDTO(1L, 1), TestDataBuilder.crearDetalleVentaDTO(2L, 1)));

        ventaService.dividirOrden(1L, nuevaOrdenDTO);

        ArgumentCaptor<DetalleVenta> detalleCaptor = ArgumentCaptor.forClass(DetalleVenta.class);
        verify(detalleVentaRepository, times(4)).save(detalleCaptor.capture());

        Map<Long, Integer> totalesPorPlato = new HashMap<>();
        Map<Long, Integer> totalesOriginal = new HashMap<>();
        Map<Long, Integer> totalesNueva = new HashMap<>();

        for (DetalleVenta detalle : detalleCaptor.getAllValues()) {
            Long idPlato = detalle.getPlato().getId();
            totalesPorPlato.merge(idPlato, detalle.getCantidad(), Integer::sum);

            if (detalle.getVenta() == ventaOriginal) {
                totalesOriginal.merge(idPlato, detalle.getCantidad(), Integer::sum);
            } else {
                totalesNueva.merge(idPlato, detalle.getCantidad(), Integer::sum);
            }
        }

        Assertions.assertEquals(3, totalesPorPlato.get(1L));
        Assertions.assertEquals(2, totalesPorPlato.get(2L));

        Assertions.assertEquals(2, totalesOriginal.get(1L));
        Assertions.assertEquals(1, totalesOriginal.get(2L));

        Assertions.assertEquals(1, totalesNueva.get(1L));
        Assertions.assertEquals(1, totalesNueva.get(2L));
    }
}
