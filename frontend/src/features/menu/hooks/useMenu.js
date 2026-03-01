import {useEffect, useState} from "react";
import MenuService from "../../../services/MenuService.js";

export const useMenu = () => {
    const [menu, setMenu] = useState([])
    const [cargandoMenu, setCargandoMenu] = useState(true)

    // Hook para los nombres de las categorias
    useEffect(() => {
        const obtenerMenu = async () => {
            const respuestaMenu = await MenuService.obtenerMenu()
            setMenu(respuestaMenu)
            setCargandoMenu(false)
        }

        obtenerMenu()
    }, [])

    return {menu, cargandoMenu}
}