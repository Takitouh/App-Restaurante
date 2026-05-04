// Hook para obtener las mesas activas en GestionOrdenes
import { useEffect } from 'react';
import MesaService from '../../../services/MesaService.js';

export function useMesasActivas({ navigate, setMesas }) {
    useEffect(() => {
        const obtenerMesas = async () => {
            const respuestaMesas = await MesaService.obtenerActivas();

            if (respuestaMesas.status === 401) {
                navigate("/login");
                return;
            }

            if (respuestaMesas.status !== 200) {
                alert("Error obteniendo las mesas.");
                console.error("STATUS: " + respuestaMesas.status + " DETALLES: " + respuestaMesas.content);
                return;
            }

            setMesas(respuestaMesas.content);
        };

        obtenerMesas();
    }, [navigate, setMesas]);
}

