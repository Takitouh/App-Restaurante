export default function TarjetaPlato({plato, onClick}) {
    const formatearPrecio = (precio) => {
        return `$${Number(precio).toLocaleString('es-CO')}`;
    };

    return (
        <div
            className="tarjeta-plato"
            onClick={onClick}
        >
            <div className="tarjeta-plato-imagen-wrapper">
                <img
                    src={"/imgs" + plato.urlImg}
                    alt={plato.nombre}
                    className="tarjeta-plato-imagen"
                />
            </div>
            <div className="tarjeta-plato-info">
                <h3 className="tarjeta-plato-nombre">{plato.nombre}</h3>
                <p className="tarjeta-plato-precio">{formatearPrecio(plato.precio)}</p>
            </div>
        </div>
    );
}