import PlatoImagen from "./PlatoImagen.jsx"

export default function CartaPlato({platoNombre, platoPrecio, platoDescripcion, urlImg, setPlatoExpanded, setIsExpanded}) {


    return (
        <li className={"carta carta-plato-layout"} key={platoNombre} onClick={() => {
            console.log("CartaPlato actualizando estado")
            setIsExpanded(true)
            setPlatoExpanded({
                nombre: platoNombre,
                precio: platoPrecio,
                urlImg: urlImg,
                descripcion: platoDescripcion
            })
        }}>
            <article className={"articulo-carta"}>
                <PlatoImagen urlImg={urlImg} divImgClass={"div-imagen-plato"}/>
                <div className={"background-blanco"}>
                    <h4 className={"plato-nombre plato-nombre-layout"}>{platoNombre}</h4>
                    <p className={"plato-precio plato-precio-layout"}>{"$ " + platoPrecio}</p>
                </div>
            </article>
        </li>
    )
}