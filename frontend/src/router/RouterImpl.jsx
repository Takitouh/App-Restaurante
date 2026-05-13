import {BrowserRouter, Route, Routes} from "react-router-dom";
import MenuPagina from "../pages/MenuPagina.jsx";
import LogInPagina from "../pages/LogInPagina.jsx";
import IndexPagina from "../pages/IndexPagina.jsx";
import GestionCategoriasPagina from "../pages/GestionCategoriasPagina.jsx";
import GestionPlatosPagina from "../pages/GestionPlatosPagina.jsx";
import GestionMesasPagina from "../pages/GestionMesasPagina.jsx";
import GestionVentasPagina from "../pages/GestionVentasPagina.jsx";
import GestionOrdenesPagina from "../pages/GestionOrdenesPagina.jsx";
import DividirOrdenesPagina from "../pages/DividirOrdenesPagina.jsx";

import GestionVendedoresPagina from "../pages/GestionVendedoresPagina.jsx";

export default function RouterImpl() {
    return (
        <BrowserRouter>

            <Routes>
                <Route path={"/"} element={<IndexPagina/>}/>
                <Route path={"/menu"} element={<MenuPagina/>}/>
                <Route path={"/login"} element={<LogInPagina/>}/>
                <Route path={"/admin/menu/categorias"} element={<GestionCategoriasPagina/>}/>
                <Route path={"/admin/menu/platos"} element={<GestionPlatosPagina/>}/>
                <Route path={"/admin/mesas"} element={<GestionMesasPagina/>}/>
                <Route path={"/admin/vendedor"} element={<GestionVendedoresPagina/>}/>
                <Route path={"/ventas"} element={<GestionVentasPagina/>}/>
                <Route path={"/ventas/orden"} element={<GestionOrdenesPagina/>}/>
                <Route path={"/ventas/dividir-orden"} element={<DividirOrdenesPagina/>}/>


            </Routes>

        </BrowserRouter>
    )
}