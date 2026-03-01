import {useEffect} from "react";
import CategoriaService from "../../../services/CategoriaService.js";

export const useEffectCategorias = (navigate, setCategoriasViejas) => {


    // Hook para obtener categorias y platos
    useEffect(() => {
        const categorias = async () => {
            const respuestaCategs = await CategoriaService.obtenerCategorias()

            if (respuestaCategs === 401) {
                navigate("/login")
            }

            if (respuestaCategs.length !== 0) {
                setCategoriasViejas(respuestaCategs)
            }
        }
        categorias()
    }, [])

}