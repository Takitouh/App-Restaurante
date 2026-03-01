import GestionMenuLayout from "../features/gestion-platos/elements/GestionMenuLayout.jsx";
import GestionPlatos from "../features/gestion-platos/sections/GestionPlatos.jsx";

export default function GestionPlatosPagina(){
    return(
        <GestionMenuLayout children={<GestionPlatos />} />
    )
}