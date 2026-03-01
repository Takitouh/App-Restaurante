import {useEffect} from "react";
import PlatosService from "../../../services/PlatosService.js";

export default function useEffectBuscarPlato(nombrePlato, busquedaClick, setBusquedaClick, setPlatosViejos) {

    useEffect(() => {
        const plato = async () => {
            if (!busquedaClick || nombrePlato === "") return

            const respuesta = await PlatosService.obtenerPlatoPorNombre(nombrePlato)
            setBusquedaClick(false)

            if (respuesta === 404){
                console.warn(`Plato ${nombrePlato} no encontrado.`)
                return
            }

            setPlatosViejos([respuesta])
        }
        plato()
    }, [busquedaClick])

}