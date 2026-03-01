export default function PlatoImagen({urlImg, divImgClass}) {
    const path = "/imgs" + urlImg
    return (
        <div className={divImgClass} key={urlImg}>
            <img src={path} alt={"Imagen del plato."} className={"imagen-plato"} key={urlImg} />
        </div>
    )
}