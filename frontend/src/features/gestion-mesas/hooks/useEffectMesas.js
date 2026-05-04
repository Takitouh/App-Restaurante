import {useEffect} from "react";
import MesaService from "../../../services/MesaService.js";

const useEffectMesas = function (numPagina, hooks) {
    useEffect(() => {
        const mesas = async () => {
            const respuestaMesas = await MesaService.obtenerTodos(numPagina - 1);
            console.log(respuestaMesas)
            if (respuestaMesas === 401) {
                hooks.navigate("/login")
            } else {

                hooks.setSearchParams({
                    page: numPagina.toString()
                })

                hooks.setMesasViejas(respuestaMesas.content);
                hooks.setMesasPagination(respuestaMesas)
            }
        };

        mesas();

    }, [numPagina]);
}

export default useEffectMesas