// Hook para guardar automáticamente la orden en curso en localStorage
import { useEffect } from 'react';

export function useAutoGuardarOrden({ carrito, propina, mesaSeleccionada }) {
    useEffect(() => {
        const hayDatosValidos =
            carrito.length > 0 ||
            mesaSeleccionada.trim() !== '' ||
            Number(propina) > 0;

        if (hayDatosValidos) {
            const ordenParaGuardar = {
                mesaSeleccionada: mesaSeleccionada,
                propina: Number(propina) <= 0 ? 0 : Number(propina),
                carrito: carrito
            };

            localStorage.setItem('ultimaOrden', JSON.stringify(ordenParaGuardar));
            console.log('Orden guardada automáticamente');
        } else {
            localStorage.removeItem('ultimaOrden');
        }
    }, [carrito, propina, mesaSeleccionada]);
}

