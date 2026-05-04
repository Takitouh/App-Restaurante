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
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.List;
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
    @DisplayName("Should create the order when given a valid CreateVentaDTO")
    void shouldCreateOrdenVenta_whenGivenCreateVentaDTO() {
        /*
        5 pizzas of 1000, plus 2 hot dogs of 250, plus 500 from tip.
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
    @DisplayName("Should edit the order with the given id with the DTO passed")
    void shouldEditOrdenVentaWithTheGivenIdWithTheDTOPassed() {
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
    @DisplayName("Should confirm the order when given a valid CreateVentaDTO")
    void shouldConfirmOrdenVenta_whenGivenIdVenta() {
        Venta venta = TestDataBuilder.crearVenta(1L, BigDecimal.valueOf(1000), Venta.VentaEstado.PENDIENTE, mesa, vendedor);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(venta));
        when(repositoryVenta.save(any(Venta.class))).thenReturn(venta);

        OrdenVentaDTO ordenVentaDTO = ventaService.confirmarOrdenVenta(1L);

        verify(repositoryVenta, times(1)).findById(1L);
        Assertions.assertNotNull(ordenVentaDTO);
        Assertions.assertEquals(Venta.VentaEstado.COMPLETA, ordenVentaDTO.estado());
    }

    @Test
    @DisplayName("Should throw IllegalStateException when trying to complete an order already completed")
    void shouldThrowIllegalState_whenCompleteOrderAlreadyCompleted() {
        Venta venta = TestDataBuilder.crearVenta(1L, BigDecimal.valueOf(1000), Venta.VentaEstado.COMPLETA, mesa, vendedor);

        when(repositoryVenta.findById(1L)).thenReturn(Optional.of(venta));

        Assertions.assertThrows(IllegalStateException.class, () -> ventaService.confirmarOrdenVenta(1L));
    }
}
