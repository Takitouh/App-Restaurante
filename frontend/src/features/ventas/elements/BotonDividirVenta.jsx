export default function BotonDividirVenta({venta, funcionDividir}) {


    return (
        <button
            className={"boton-dividir-venta"}
            onClick={() => funcionDividir(venta)}>

            <img width="24" height="24" src="https://img.icons8.com/material-rounded/24/FFFFFF/split.png" alt="split"/>

            Dividir
        </button>
    )
}