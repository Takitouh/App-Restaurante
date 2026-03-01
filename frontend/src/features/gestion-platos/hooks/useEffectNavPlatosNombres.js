import {useEffect, useState} from "react";
import PlatosService from "../../../services/PlatosService.js";

export const useEffectNavPlatosNombres = (busqNombre, setNombresPlatos) => {
    const [ultimaPeticion, setUltimaPeticion] = useState(Date.now())
    useEffect(() => {
        const platos = async () => {
            const nuevaPeticion = Date.now()
            if (busqNombre.trim() === "") {
                setNombresPlatos("")
                return
            }
            if ((nuevaPeticion - ultimaPeticion) < 500) return

            const respuesta = await PlatosService.obtenerNombresPlatosCoincidencia(busqNombre)

            setNombresPlatos(respuesta)
            setUltimaPeticion(Date.now())
        }

        platos()

    }, [busqNombre])
}