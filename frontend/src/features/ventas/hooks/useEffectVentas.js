import {useEffect} from "react";
import VentaService from "../../../services/VentaService.js";

export const useEffectVentas = (navigate, setVentasPendientes) => {

    useEffect(() => {
        const ventas = async () => {
            const respuestaVentas = await VentaService.obtenerPendientes();
            console.log("EJECUTANDO")
            if (respuestaVentas === 401) {
                navigate("/login");
                return;
            }

            if (respuestaVentas.length !== 0) {
                setVentasPendientes(respuestaVentas);
            }
        };

        ventas()
        const intervalId = setInterval(ventas, 10000)

        return () => {
            clearInterval(intervalId)
        }

    }, [navigate, setVentasPendientes]);
};