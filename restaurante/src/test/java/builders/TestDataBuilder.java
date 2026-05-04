package builders;

import com.v1.restaurante.dto.CrearDetalleVentaDTO;
import com.v1.restaurante.dto.CrearVentaDTO;
import com.v1.restaurante.dto.EditarVentaDTO;
import com.v1.restaurante.entity.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public class TestDataBuilder {

    public static Venta crearVenta(Long idVenta, BigDecimal total, Venta.VentaEstado estado, Mesa mesa, Vendedor vendedor) {
        return new Venta(idVenta, total, BigDecimal.ZERO, Timestamp.from(Instant.now()), estado, mesa, vendedor);
    }

    public static CrearVentaDTO crearVentaDTO(String numMesa, BigDecimal propina, List<CrearDetalleVentaDTO> detalles) {
        return new CrearVentaDTO(numMesa, propina, detalles);
    }

    public static Plato crearPlato(String nombre, BigDecimal precio) {
        return new Plato(1L, nombre, precio, "Descripción", true, "ruta/imagen.webp", null);
    }

    public static DetalleVenta crearDetalleVenta(Long idDetalle, int cantidad, BigDecimal precioUnitario, BigDecimal subTotal, Venta venta, Plato plato) {
        return new DetalleVenta(idDetalle, cantidad,  precioUnitario, subTotal, venta, plato);
    }

    public static CrearDetalleVentaDTO crearDetalleVentaDTO(Long idPlato, int cantidad) {
        return new CrearDetalleVentaDTO(idPlato, cantidad);
    }

    public static EditarVentaDTO crearEditarVentaDTO(String numMesa, BigDecimal propina, List<CrearDetalleVentaDTO> detalles) {
        return new EditarVentaDTO(numMesa, propina, detalles);
    }

    public static Mesa crearMesa(Long idMesa, String numMesa, boolean activo) {
        return new Mesa(idMesa, numMesa, activo);
    }

    public static Vendedor crearVendedor(Long idVendedor, Usuario usuario, Vendedor.VendedorEstado estado) {
        return new Vendedor(idVendedor, usuario, estado);
    }

}
