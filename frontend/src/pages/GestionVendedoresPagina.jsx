import GestionVendedores from "../features/gestion-vendedores/sections/GestionVendedores.jsx";
import GestionMenuLayout from "../features/gestion-platos/elements/GestionMenuLayout.jsx";

export default function GestionVendedoresPagina(){
    return (<GestionMenuLayout children={<GestionVendedores />}/> )
}

