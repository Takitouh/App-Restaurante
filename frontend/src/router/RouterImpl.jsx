import {BrowserRouter, Route, Routes} from "react-router-dom";
import MenuPagina from "../pages/MenuPagina.jsx";
import LogInPagina from "../pages/LogInPagina.jsx";
import IndexPagina from "../pages/IndexPagina.jsx";
import GestionCategoriasPagina from "../pages/GestionCategoriasPagina.jsx";
import GestionPlatosPagina from "../pages/GestionPlatosPagina.jsx";

export default function RouterImpl() {
    return (
        <BrowserRouter>

            <Routes>
                <Route path={"/"} element={<IndexPagina/>}/>
                <Route path={"/menu"} element={<MenuPagina/>}/>
                <Route path={"/login"} element={<LogInPagina/>}/>
                <Route path={"/admin-menu/categorias"} element={<GestionCategoriasPagina/>}/>
                <Route path={"/admin-menu/platos"} element={<GestionPlatosPagina/>}/>

            </Routes>

        </BrowserRouter>
    )
}