import {useEffect} from "react";
import PlatosService from "../../../services/PlatosService.js";
import {useSearchParams} from "react-router-dom";

export const useEffectPlatos = (navigate, setPlatosViejos, setPlatosPaginacion, categoriaFiltro) => {
    const [searchParams, setSearchParams] = useSearchParams()
    let numPagina = 1
    numPagina = searchParams.get("page")
    numPagina = numPagina ? numPagina : 1


    // Hook para obtener categorias y platos
    useEffect(() => {
        const platos = async () => {
            //Restamos uno para que la paginacion se sincronice con la nav bar que empieza desde 1 y no 0
            const respuestaPlatos = await PlatosService.obtenerPlatos(numPagina - 1, categoriaFiltro)
            setPlatosPaginacion(respuestaPlatos)

            if (respuestaPlatos === 401) {
                navigate("/login")
            }

            if (respuestaPlatos === 400) {
                console.warn("Bad request")
                return
            }

            if (respuestaPlatos.length !== 0) {
                setSearchParams({
                    categoria: categoriaFiltro,
                    page: numPagina.toString()
                })
                const platosExistentes = respuestaPlatos.content.map(platoExistente => {
                    return {
                        ...platoExistente,
                        idCategoria: null,
                        errorNombre: "",
                        errorPrecio: "",
                        errorDescripcion: "",
                        errorImg: "",
                        errorIdCategoria: ""
                    }
                })
                setPlatosViejos(platosExistentes)
            }
        }

        platos()
    }, [numPagina, categoriaFiltro])
}