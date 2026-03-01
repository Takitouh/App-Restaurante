import GestionMenuLayout from "../features/gestion-platos/elements/GestionMenuLayout.jsx";
import GestionCategorias from "../features/gestion-categorias/sections/GestionCategorias.jsx";

export default function GestionCategoriasPagina() {
    return (
        <GestionMenuLayout children={<GestionCategorias/>}/>
    )
}