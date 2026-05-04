import {useEffect} from "react";
import VendedorService from "../../../services/VendedorService.js";

export const useEffectVendedores = (numPagina, navigate, setVendedoresViejos, setVendedoresPaginacion, estado) => {
    useEffect(() => {
        const vendedores = async () => {
            const respuestaVendedores = await VendedorService.obtenerTodos(numPagina - 1, estado);

            if (respuestaVendedores.status === 401) {
                navigate("/login");
                return;
            }

            if (respuestaVendedores.status === 400) {
                console.warn("Bad request");
                return;
            }

            // Spring devuelve Page<T>: el array real está en paginaData.content,
            // no directamente en respuestaVendedores.content (que es el objeto Page completo).
            const paginaData = respuestaVendedores.content;
            const vendedoresExistentes = (Array.isArray(paginaData?.content) ? paginaData.content : []).map(vendedorExistente => {
                return {
                    ...vendedorExistente, // incluye activo tal cual viene del backend
                    password: "",
                    confirmPassword: "",
                    errorNombre: "",
                    errorPassword: ""
                };
            });

            setVendedoresViejos(vendedoresExistentes);
            setVendedoresPaginacion(paginaData); // PaginationNavBar espera el objeto Page de Spring
        };

        vendedores();
    }, [numPagina, navigate, estado]);
};