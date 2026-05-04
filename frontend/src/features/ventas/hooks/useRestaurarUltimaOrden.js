// Hook para restaurar automáticamente la última orden guardada en localStorage
import { useEffect } from 'react';

export function useRestaurarUltimaOrden({ setCarrito, setMesaSeleccionada, setPropina }) {
    useEffect(() => {
        const ultimaOrdenJSON = localStorage.getItem('ultimaOrden');

        if (ultimaOrdenJSON) {
            try {
                const ultimaOrden = JSON.parse(ultimaOrdenJSON);

                if (ultimaOrden.carrito && ultimaOrden.carrito.length > 0) {
                    setCarrito(ultimaOrden.carrito);
                    setMesaSeleccionada(ultimaOrden.mesaSeleccionada || '');
                    setPropina(ultimaOrden.propina || 0);

                    console.log('Datos previos restaurados de última orden');
                }
            } catch (e) {
                console.error('Error parseando última orden:', e);
                localStorage.removeItem('ultimaOrden');
            }
        }
    }, [setCarrito, setMesaSeleccionada, setPropina]);
}

