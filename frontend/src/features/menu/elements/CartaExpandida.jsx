import PlatoImagen from "./PlatoImagen.jsx";
import {useHideScrollBar} from "../hooks/useHideScrollBar.js";
import BotonCerrar from "../../../components/BotonCerrar.jsx";

export default function CartaExpandida({isExpanded, setIsExpanded,plato}) {

    useHideScrollBar()

    if (!isExpanded) {
        return
    }


    return (
        <div className={"card-shadow"}>
            <article className={"carta-expandida carta"}>
                <BotonCerrar setIsExpanded={setIsExpanded}/>

                <PlatoImagen urlImg={plato.urlImg} divImgClass={"div-imagen-plato-expandido"}/>
                <div className={"detalles-carta-expandida"}>
                    <h4 className={"plato-nombre plato-nombre-carta-expandida"}>{plato.nombre}</h4>
                    <p className={"plato-precio plato-precio-carta-expandida"}>{"$ " + plato.precio}</p>
                    <p className={"plato-descripcion plato-descripcion-carta-expandida"}>{plato.descripcion}</p>
                </div>
            </article>
        </div>
    )
}