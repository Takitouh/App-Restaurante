import {useState} from "react";
import {useEffectNavPlatosNombres} from "../hooks/useEffectNavPlatosNombres.js";
import useEffectBuscarPlato from "../hooks/useEffectBuscarPlato.js";

export default function BusquedaPlatoNavBar({setPlatosViejos}) {
    const [busqCoincidencia, setBusqCoincidencia] = useState("")
    const [busquedaClick, setBusquedaClick] = useState(false)
    const [nombresPlatos, setNombresPlatos] = useState([])
    useEffectNavPlatosNombres(busqCoincidencia, setNombresPlatos)
    useEffectBuscarPlato(busqCoincidencia, busquedaClick, setBusquedaClick, setPlatosViejos)

    return (<nav className={"nav-busqueda"}>
        <div className={"busqueda-platos-coincidencia"}>
            <label className={"label-plato"}> Buscar
            <input className={"input-plato"} name={"platos-coincidentes"} placeholder={"Buscar"}
                   type={"text"} onChange={(e) => {
                setBusqCoincidencia(e.target.value)

            }} value={busqCoincidencia}/>
            </label>
            <div className={"platos-coincidencia"}>
                {nombresPlatos.length === 0 ? <></> : nombresPlatos.map(nombrePlat => {
                    return (<button className={"busqueda-sugerencia"} key={nombrePlat} onClick={() => {
                        setBusqCoincidencia(nombrePlat)
                    }}>{nombrePlat}</button>)
                })}
            </div>
        </div>
        <button className={"boton-busqueda"} onClick={() => {
            setBusquedaClick(true)
        }
        }>Buscar
        </button>
    </nav>)
}