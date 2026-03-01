import Titulo from "../../../components/Titulo.jsx";
import CartaPlato from "../../../features/menu/elements/CartaPlato.jsx";
import CartaExpandida from "../elements/CartaExpandida.jsx";
import {useEffect, useState} from "react";

export default function Menu({menu}) {
    const [isExpanded, setIsExpanded] = useState(false)
    const [platoExpanded, setPlatoExpanded] = useState({})


    useEffect(() => {
        const closePlatoExpanded = (e) => {
            if (!e.target.closest(".carta")) {
                setIsExpanded(false)
            }
        }
        window.addEventListener("click", (e) => closePlatoExpanded(e))
    }, [])

    const cartaExpandida = isExpanded ?
        <CartaExpandida plato={platoExpanded} isExpanded={isExpanded} setIsExpanded={setIsExpanded}/> : <></>


    return (
        <main>
            {menu.map(categoria => (
                <section key={categoria.nombre} className={"seccion-menu"} id={categoria.nombre}>
                    <Titulo tituloMsj={categoria.nombre}/>
                    <ul className="lista-cartas">
                        {categoria.platos.map(plato => (
                            <CartaPlato setPlatoExpanded={setPlatoExpanded} setIsExpanded={setIsExpanded}
                                        platoNombre={plato.nombre}
                                        platoPrecio={plato.precio}
                                        urlImg={plato.urlImg}
                                        platoDescripcion={plato.descripcion}
                                        key={plato.nombre}

                            />
                        ))}
                    </ul>
                </section>
            ))}
            {cartaExpandida}
        </main>
    )
}