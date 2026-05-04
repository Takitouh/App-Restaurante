// Hook para gestionar el estado de edición de una venta en GestionOrdenes
import { useEffect } from 'react';

export function useVentaEdicion({ location, setEnEdicion, setVentaId, setMesaSeleccionada, setPropina, setCarrito }) {
    useEffect(() => {
        let ventaEditar = null;
        let modoEdicion = false;

        if (location.state?.ventaEditar && location.state?.enEdicion) {
            ventaEditar = location.state.ventaEditar;
            modoEdicion = location.state.enEdicion;

        } else {
            const ventaGuardada = localStorage.getItem('ventaEnEdicion');
            if (ventaGuardada) {
                try {
                    ventaEditar = JSON.parse(ventaGuardada);
                    modoEdicion = true;
                } catch (e) {
                    console.error("Error parseando venta del localStorage:", e);
                    localStorage.removeItem('ventaEnEdicion');
                }
            }
        }

        if (ventaEditar && modoEdicion) {
            setEnEdicion(true);
            setVentaId(ventaEditar.id);
            setMesaSeleccionada(ventaEditar.numMesa);
            setPropina(ventaEditar.propina);

            const carritoEdicion = ventaEditar.detalles.map(detalle => ({
                idPlato: detalle.idPlato,
                nombre: detalle.nombrePlato,
                precio: detalle.subTotal / detalle.cantidad, // Calcular precio unitario
                cantidad: detalle.cantidad
            }));

            setCarrito(carritoEdicion);
        }
    }, [location.state, setEnEdicion, setVentaId, setMesaSeleccionada, setPropina, setCarrito]);
}

