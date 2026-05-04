import GestionMesas from "../features/gestion-mesas/sections/GestionMesas.jsx";
import GestionMenuLayout from "../features/gestion-platos/elements/GestionMenuLayout.jsx";

export default function GestionMesasPagina(){
    return (<GestionMenuLayout children={<GestionMesas />}/> )
}