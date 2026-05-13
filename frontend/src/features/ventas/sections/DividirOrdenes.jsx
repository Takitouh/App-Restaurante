import {useState, useEffect} from "react";
import {useLocation, useNavigate} from "react-router-dom";
import LabelTexto from "../../../components/LabelTexto.jsx";
import VentaService from "../../../services/VentaService.js";


const formatearPrecio = (precio) =>
    `$${Number(precio).toLocaleString("es-CO")}`;

const inicializarItemsIzquierda = (detalles) =>
    detalles.map((detalle) => ({
        idDetalle: detalle.idDetalle,
        idPlato: detalle.idPlato,
        nombrePlato: detalle.nombrePlato,
        cantidadDisponible: detalle.cantidad,
        cantidadSeleccionada: 0,
        precioPorUnidad: detalle.subTotal / detalle.cantidad,
    }));


export default function DividirOrdenes() {
    const location = useLocation();
    const navigate = useNavigate();

    const [itemsIzquierda, setItemsIzquierda] = useState([]);
    const [itemsDerecha, setItemsDerecha] = useState([]);
    const [propinaNuevaOrden, setPropinaNuevaOrden] = useState(0);
    const [cargando, setCargando] = useState(false);
    const [cargandoVenta, setCargandoVenta] = useState(true);
    const [mensajeEstado, setMensajeEstado] = useState({tipo: "", texto: ""});
    const [ventaOriginal, setVentaOriginal] = useState(null);
    


    useEffect(() => {
        const id = location.state?.venta?.id;

        const obtenerVenta = async () => {
            if (!id) {
                setCargandoVenta(false);
                return;
            }

            const respuesta = await VentaService.obtenerPendiente(id);

            if (!respuesta || typeof respuesta === "number") {
                setVentaOriginal(null);
                setItemsIzquierda([]);
                setCargandoVenta(false);
                return;
            }

            setVentaOriginal(respuesta);
            setItemsIzquierda(inicializarItemsIzquierda(respuesta.detalles));
            setCargandoVenta(false);
        };

        obtenerVenta();
    }, [location.state]);


    // ── Cálculos derivados ────────────────────────────────────────────────────

    const totalDisponibleActual = itemsIzquierda.reduce(
        (sum, item) => sum + (item.cantidadDisponible - item.cantidadSeleccionada),
        0
    );

    const haySeleccionActiva = itemsIzquierda.some(
        (item) => item.cantidadSeleccionada > 0
    );

    const calcularSubtotalNuevaOrden = () =>
        itemsDerecha.reduce(
            (sum, item) => sum + item.precioPorUnidad * item.cantidad,
            0
        );

    const calcularTotalNuevaOrden = () =>
        calcularSubtotalNuevaOrden() + Number(propinaNuevaOrden);

    // ── Regla de negocio: la orden original siempre debe conservar ≥ 1 unidad ─

    const puedeIncrementar = (item) => {
        if (item.cantidadSeleccionada >= item.cantidadDisponible) return false;
        if (totalDisponibleActual <= 1) return false;
        return true;
    };

    // ── Handlers: selección en panel izquierdo ────────────────────────────────

    const incrementarSeleccion = (idPlato) => {
        setItemsIzquierda(itemsIzquierda.map((item) =>
            item.idPlato === idPlato && puedeIncrementar(item)
                ? {...item, cantidadSeleccionada: item.cantidadSeleccionada + 1}
                : item
        ));
    };

    const decrementarSeleccion = (idPlato) => {
        setItemsIzquierda(itemsIzquierda.map((item) =>
            item.idPlato === idPlato && item.cantidadSeleccionada > 0
                ? {...item, cantidadSeleccionada: item.cantidadSeleccionada - 1}
                : item
        ));
    };

    // ── Handler: transferir items seleccionados → panel derecho ───────────────

    const transferirItems = () => {
        const itemsConSeleccion = itemsIzquierda.filter(
            (item) => item.cantidadSeleccionada > 0
        );
        if (itemsConSeleccion.length === 0) return;

        const nuevosItemsDerecha = [...itemsDerecha];
        itemsConSeleccion.forEach((itemSeleccionado) => {
            const existente = nuevosItemsDerecha.find(
                (i) => i.idPlato === itemSeleccionado.idPlato
            );
            if (existente) {
                existente.cantidad += itemSeleccionado.cantidadSeleccionada;
            } else {
                nuevosItemsDerecha.push({
                    idPlato: itemSeleccionado.idPlato,
                    nombrePlato: itemSeleccionado.nombrePlato,
                    precioPorUnidad: itemSeleccionado.precioPorUnidad,
                    cantidad: itemSeleccionado.cantidadSeleccionada,
                });
            }
        });

        setItemsIzquierda(
            itemsIzquierda
                .map((item) => ({
                    ...item,
                    cantidadDisponible:
                        item.cantidadDisponible - item.cantidadSeleccionada,
                    cantidadSeleccionada: 0,
                }))
                .filter((item) => item.cantidadDisponible > 0)
        );

        setItemsDerecha(nuevosItemsDerecha);
        setMensajeEstado({tipo: "", texto: ""});
    };

    // ── Handler: quitar un item del panel derecho → vuelve a la izquierda ─────

    const quitarItemDerecha = (idPlato) => {
        const itemAQuitar = itemsDerecha.find((i) => i.idPlato === idPlato);
        if (!itemAQuitar) return;

        const existenteIzquierda = itemsIzquierda.find(
            (i) => i.idPlato === idPlato
        );

        if (existenteIzquierda) {
            setItemsIzquierda(itemsIzquierda.map((i) =>
                i.idPlato === idPlato
                    ? {...i, cantidadDisponible: i.cantidadDisponible + itemAQuitar.cantidad}
                    : i
            ));
        } else {
            setItemsIzquierda([
                ...itemsIzquierda,
                {
                    idPlato: itemAQuitar.idPlato,
                    nombrePlato: itemAQuitar.nombrePlato,
                    cantidadDisponible: itemAQuitar.cantidad,
                    cantidadSeleccionada: 0,
                    precioPorUnidad: itemAQuitar.precioPorUnidad,
                },
            ]);
        }

        setItemsDerecha(itemsDerecha.filter((i) => i.idPlato !== idPlato));
    };

    // ── Handler: revertir TODOS los items → vuelven a la izquierda ────────────

    const revertirTodos = () => {
        const itemsRestaurados = [...itemsIzquierda];

        itemsDerecha.forEach((itemDerecha) => {
            const existente = itemsRestaurados.find(
                (i) => i.idPlato === itemDerecha.idPlato
            );
            if (existente) {
                existente.cantidadDisponible += itemDerecha.cantidad;
            } else {
                itemsRestaurados.push({
                    idPlato: itemDerecha.idPlato,
                    nombrePlato: itemDerecha.nombrePlato,
                    cantidadDisponible: itemDerecha.cantidad,
                    cantidadSeleccionada: 0,
                    precioPorUnidad: itemDerecha.precioPorUnidad,
                });
            }
        });

        setItemsIzquierda(itemsRestaurados);
        setItemsDerecha([]);
        setPropinaNuevaOrden(0);
        setMensajeEstado({tipo: "", texto: ""});
    };

    // ── Handler: confirmar y crear la nueva orden ──────────────────────────────

    const confirmarNuevaOrden = async () => {
        if (itemsDerecha.length === 0 || cargando) return;

        setCargando(true);
        setMensajeEstado({tipo: "", texto: ""});

        // DTO para la NUEVA orden (items del panel derecho)
        const nuevaOrdenDTO = {
            numMesa: ventaOriginal.numMesa,
            propina: Number(propinaNuevaOrden) <= 0 ? 0 : Number(propinaNuevaOrden),
            detallesVenta: itemsDerecha.map((item) => ({
                idPlato: item.idPlato,
                cantidad: item.cantidad,
            })),
        };

        const respuestaNuevaOrden = await VentaService.dividirOrden(
            ventaOriginal.id,
            nuevaOrdenDTO
        );

        const exito = respuestaNuevaOrden?.status === 201 || respuestaNuevaOrden?.status === 200;
        if (exito) {
            setItemsDerecha([]);
            setPropinaNuevaOrden(0);
            setMensajeEstado({
                tipo: "exito",
                texto: `Nueva orden creada exitosamente para la mesa ${ventaOriginal.numMesa}.`,
            });

            if (respuestaNuevaOrden?.data) {
                setVentaOriginal({
                    ...ventaOriginal,
                    total: respuestaNuevaOrden.data.totalVentaOriginal,
                    propina: respuestaNuevaOrden.data.propinaOriginal,
                });
            }
        } else {
            setMensajeEstado({
                tipo: "error",
                texto: "Ocurrió un error al crear la nueva orden. Inténtalo de nuevo.",
            });
        }

        setCargando(false);
    };

    // ── Guardia: si no llega la venta por state, redirigir ───────────────────

    if (cargandoVenta) {
        return (
            <div className="carta gestion-container">
                <p>Cargando orden...</p>
            </div>
        );
    }

    if (!ventaOriginal) {
        return (
            <div className="carta gestion-container">
                <p>No se encontró la orden a dividir.</p>
                <button
                    className="boton-volver"
                    onClick={() => navigate("/ventas")}
                >
                    ← Volver a Ventas
                </button>
            </div>
        );
    }

    // ── Render ────────────────────────────────────────────────────────────────

    return (
        <>

            <div className="dividir-orden-container">

                {/* ── Top bar ── */}
                <div className="dividir-orden-topbar">
                    <div className="dividir-topbar-izquierda">
                        <button
                            className="boton-volver"
                            onClick={() => navigate("/ventas")}
                        >
                            ← Volver a Ventas
                        </button>
                        <span className="dividir-orden-badge">
                            Orden #{ventaOriginal.id}
                        </span>
                        <span className="dividir-mesa-label">
                            Mesa {ventaOriginal.numMesa}
                        </span>
                    </div>
                    <h2 className="dividir-titulo">Dividir orden</h2>
                </div>

                <div className="dividir-orden-grid">

                    {/* ══════════════════════════════════════════
                        PANEL IZQUIERDO — Orden original
                    ══════════════════════════════════════════ */}
                    <div className="dividir-panel dividir-panel-izquierdo">

                        <div className="dividir-panel-header">
                            <p className="dividir-panel-titulo">Orden original</p>
                            <p className="dividir-panel-subtitulo">
                                {totalDisponibleActual}{" "}
                                {totalDisponibleActual === 1
                                    ? "producto restante"
                                    : "productos restantes"}
                            </p>
                        </div>

                        <div className="dividir-items-lista">
                            {itemsIzquierda.map((item) => {
                                const puedeInc = puedeIncrementar(item);
                                const puedeDec = item.cantidadSeleccionada > 0;

                                return (
                                    <div
                                        key={item.idPlato}
                                        className={`dividir-item-card ${
                                            item.cantidadSeleccionada > 0
                                                ? "dividir-item-seleccionado"
                                                : ""
                                        }`}
                                    >
                                        <div className="dividir-item-info">
                                            <span className="dividir-item-nombre">
                                                {item.nombrePlato}
                                            </span>
                                            <span className="dividir-item-precio-unitario">
                                                {formatearPrecio(item.precioPorUnidad)}
                                            </span>
                                        </div>

                                        <div className="dividir-item-controles">
                                            <span className="dividir-item-disponible">
                                                Disponibles: {item.cantidadDisponible}
                                            </span>
                                            <div className="dividir-selector-cantidad">
                                                <button
                                                    className="boton-cantidad"
                                                    onClick={() => decrementarSeleccion(item.idPlato)}
                                                    disabled={!puedeDec}
                                                >
                                                    -
                                                </button>
                                                <input
                                                    type="text"
                                                    value={item.cantidadSeleccionada}
                                                    readOnly
                                                    className="input-cantidad"
                                                />
                                                <button
                                                    className="boton-cantidad"
                                                    onClick={() => incrementarSeleccion(item.idPlato)}
                                                    disabled={!puedeInc}
                                                >
                                                    +
                                                </button>
                                            </div>
                                        </div>
                                    </div>
                                );
                            })}
                        </div>

                        <div className="dividir-panel-footer">
                            <button
                                className={`boton-transferir ${
                                    !haySeleccionActiva ? "boton-desactivado" : ""
                                }`}
                                onClick={transferirItems}
                                disabled={!haySeleccionActiva}
                            >
                                Pasar a nueva orden →
                            </button>
                            <p className="dividir-hint">
                                {haySeleccionActiva
                                    ? `${itemsIzquierda.reduce(
                                        (s, i) => s + i.cantidadSeleccionada,
                                        0
                                    )} producto(s) seleccionado(s)`
                                    : "Elige al menos un producto"}
                            </p>
                        </div>
                    </div>

                    {/* ══════════════════════════════════════════
                        PANEL DERECHO — Nueva orden
                    ══════════════════════════════════════════ */}
                    <div className="dividir-panel dividir-panel-derecho">

                        <div className="dividir-panel-header">
                            <p className="dividir-panel-titulo">Nueva orden</p>
                            <p className="dividir-panel-subtitulo">
                                Mesa {ventaOriginal.numMesa} · Confirma antes de crear
                            </p>
                        </div>

                        {/* Lista de items en la nueva orden */}
                        <div className="dividir-nueva-orden-contenido">
                            {itemsDerecha.length === 0 ? (
                                <div className="dividir-estado-vacio">
                                    <p className="dividir-vacio-icono">📋</p>
                                    <p className="dividir-vacio-texto">
                                        Pasa productos desde la izquierda
                                        <br/>
                                        para crear una nueva orden
                                    </p>
                                </div>
                            ) : (
                                <div className="lista-items-carrito">
                                    {itemsDerecha.map((item) => (
                                        <div key={item.idPlato} className="item-carrito">
                                            <div className="item-carrito-info">
                                                <h4 className="item-nombre">
                                                    {item.nombrePlato}
                                                </h4>
                                                <p className="item-precio-unitario">
                                                    {formatearPrecio(item.precioPorUnidad)} c/u
                                                </p>
                                            </div>

                                            <button
                                                className="boton-eliminar-item"
                                                onClick={() => quitarItemDerecha(item.idPlato)}
                                                title="Quitar de la nueva orden"
                                            >
                                                🗑️
                                            </button>

                                            <div className="item-cantidad-controles">
                                                <span className="dividir-item-cantidad-fija">
                                                    x{item.cantidad}
                                                </span>
                                                <span className="item-subtotal">
                                                    {formatearPrecio(
                                                        item.precioPorUnidad * item.cantidad
                                                    )}
                                                </span>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>

                        {/* Totales + propina */}
                        <div className="carrito-propina">
                            <LabelTexto
                                textoLabel="Propina (opcional)"
                                textoError=""
                                nameProp="propinaNuevaOrden"
                                typeProp="number"
                                extraLabelClass="label-propina"
                                extraInputClass="input-propina"
                                onChangeFunc={(e) => {
                                    const num = e.target.value;
                                    if (num === "" || /^\d+$/.test(num)) {
                                        setPropinaNuevaOrden(
                                            num === "" ? 0 : Number(num)
                                        );
                                    }
                                }}
                                value={propinaNuevaOrden}
                                inputMode="numeric"
                            />
                        </div>

                        <div className="carrito-totales">
                            <div className="total-row">
                                <span>Subtotal:</span>
                                <span className="total-monto">
                                    {formatearPrecio(calcularSubtotalNuevaOrden())}
                                </span>
                            </div>

                            {propinaNuevaOrden > 0 && (
                                <div className="total-row">
                                    <span>Propina:</span>
                                    <span className="total-monto">
                                        {formatearPrecio(propinaNuevaOrden)}
                                    </span>
                                </div>
                            )}

                            <div className="total-row total-final">
                                <span>TOTAL:</span>
                                <span className="total-monto-final">
                                    {formatearPrecio(calcularTotalNuevaOrden())}
                                </span>
                            </div>
                        </div>

                        {/* Mensaje de éxito / error (sin salir de la página) */}
                        {mensajeEstado.texto && (
                            <div className={`dividir-mensaje dividir-mensaje-${mensajeEstado.tipo}`}>
                                {mensajeEstado.texto}
                            </div>
                        )}

                        {/* Acciones del panel derecho */}
                        <div className="dividir-panel-footer dividir-footer-acciones">
                            <button
                                className={`boton-revertir ${
                                    itemsDerecha.length === 0 || cargando
                                        ? "boton-desactivado"
                                        : ""
                                }`}
                                onClick={revertirTodos}
                                disabled={itemsDerecha.length === 0 || cargando}
                            >
                                ↩ Revertir todos
                            </button>

                            <button
                                className={`boton-crear-orden ${
                                    cargando || itemsDerecha.length === 0
                                        ? "boton-desactivado"
                                        : ""
                                }`}
                                onClick={confirmarNuevaOrden}
                                disabled={cargando || itemsDerecha.length === 0}
                            >
                                {cargando ? "Creando..." : "CREAR NUEVA ORDEN"}
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
}