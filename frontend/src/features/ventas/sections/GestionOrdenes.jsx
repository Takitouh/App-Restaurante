import {useState} from "react";
import {useLocation, useNavigate} from "react-router-dom";
import {useMenu} from "../../menu/hooks/useMenu.js";
import SelectMesa from "../elements/SelectMesa.jsx";
import TarjetaPlato from "../elements/TarjetaPlato.jsx";
import LabelTexto from "../../../components/LabelTexto.jsx";
import VentaService from "../../../services/VentaService.js";
import {useVentaEdicion} from "../hooks/useVentaEdicion.js";
import {useMesasActivas} from "../hooks/useMesasActivas.js";
import {useAutoGuardarOrden} from "../hooks/useAutoGuardarOrden.js";
import {useRestaurarUltimaOrden} from "../hooks/useRestaurarUltimaOrden.js";

export default function GestionOrdenes() {
    const [carrito, setCarrito] = useState([]);
    const [mesas, setMesas] = useState([]);
    const [categoriaSeleccionada, setCategoriaSeleccionada] = useState('Todas');
    const [searchTerm, setSearchTerm] = useState('');
    const [mesaSeleccionada, setMesaSeleccionada] = useState('');
    const [propina, setPropina] = useState(0);
    const [errorMesa, setErrorMesa] = useState('');
    const [cargando, setCargando] = useState(false);
    const [enEdicion, setEnEdicion] = useState(false);
    const [ventaId, setVentaId] = useState(null);

    const {menu, cargandoMenu} = useMenu();
    const navigate = useNavigate();
    const location = useLocation();

    useVentaEdicion({location, setEnEdicion, setVentaId, setMesaSeleccionada, setPropina, setCarrito})

    useMesasActivas({navigate, setMesas})

    useRestaurarUltimaOrden({setCarrito, setMesaSeleccionada, setPropina})

    useAutoGuardarOrden({carrito, propina, mesaSeleccionada})

    // Obtener todas las categorías del menú
    const categorias = ['Todas', ...menu.map(cat => cat.nombre)];

    // Obtener todos los platos filtrados
    const platosFiltrados = (() => {
        let platos = [];

        if (categoriaSeleccionada === 'Todas') {
            menu.forEach(categoria => {
                platos.push(...categoria.platos.map(p => ({
                    ...p,
                    categoria: categoria.nombre
                })));
            });
        } else {
            const categoriaEncontrada = menu.find(cat => cat.nombre === categoriaSeleccionada);
            if (categoriaEncontrada) {
                platos = categoriaEncontrada.platos.map(p => ({
                    ...p,
                    categoria: categoriaEncontrada.nombre
                }));
            }
        }


        if (searchTerm.trim()) {
            platos = platos.filter(p =>
                p.nombre.toLowerCase().includes(searchTerm.toLowerCase())
            );
        }

        return platos;
    })();

    const agregarAlCarrito = (plato) => {
        const existente = carrito.find(item => item.nombre === plato.nombre);
        if (existente) {
            setCarrito(carrito.map(item =>
                item.nombre === plato.nombre
                    ? {...item, cantidad: item.cantidad + 1}
                    : item
            ));
        } else {
            setCarrito([...carrito, {
                idPlato: plato.id,
                nombre: plato.nombre,
                precio: plato.precio,
                cantidad: 1
            }]);
        }
    };

    const actualizarCantidad = (idPlato, incremento) => {
        setCarrito(carrito.map(item =>
            item.idPlato === idPlato
                ? {...item, cantidad: item.cantidad + incremento}
                : item
        ).filter(item => item.cantidad > 0));
    };

    const eliminarDelCarrito = (idPlato) => {
        setCarrito(carrito.filter(item => item.idPlato !== idPlato));
    };

    const calcularSubtotal = () => {
        return carrito.reduce((sum, item) => sum + (item.precio * item.cantidad), 0);
    };

    const calcularTotal = () => {
        return calcularSubtotal() + Number(propina);
    };

    const formatearPrecio = (precio) => {
        return `$${Number(precio).toLocaleString('es-CO')}`;
    };

    const limpiarFormulario = () => {
        setCarrito([]);
        setMesaSeleccionada('');
        setPropina(0);
        setEnEdicion(false);
        setVentaId(null);
        localStorage.removeItem('ventaEnEdicion');
    };

    const cancelarEdicion = () => {
        limpiarFormulario();
        navigate('/ventas');
    };

    const crearOrden = async () => {
        if (carrito.length === 0) {
            alert("El carrito está vacío.");
            return;
        }

        if (!mesaSeleccionada.trim()) {
            setErrorMesa("Debe seleccionar una mesa.");
            return;
        }

        setErrorMesa('');
        setCargando(true);

        const ventaDTO = {
            numMesa: mesaSeleccionada,
            propina: Number(propina) <= 0 ? 0 : Number(propina),
            detallesVenta: carrito.map(item => ({
                idPlato: item.idPlato,
                cantidad: item.cantidad
            }))
        };

        const respuesta = await VentaService.crearOrdenVenta(ventaDTO);

        if (respuesta.status === 200) {
            localStorage.removeItem('ultimaOrden')
        }

        limpiarFormulario();
        navigate('/ventas');

        setCargando(false);
    };

    const actualizarOrden = async () => {
        if (carrito.length === 0) {
            alert("El carrito está vacío.");
            return;
        }

        if (!mesaSeleccionada.trim()) {
            setErrorMesa("Debe seleccionar una mesa.");
            return;
        }

        setErrorMesa('');
        setCargando(true);

        const editarVentaDTO = {
            numMesa: mesaSeleccionada,
            propina: Number(propina) <= 0 ? 0 : Number(propina),
            detallesVenta: carrito.map(item => ({
                idPlato: item.idPlato,
                cantidad: item.cantidad
            }))
        };

        const respuesta = await VentaService.actualizar(ventaId, editarVentaDTO);

        if (respuesta) {
            limpiarFormulario();
            navigate('/ventas');
        }

        setCargando(false);
    };

    if (cargandoMenu) {
        return (
            <div className="carta gestion-container">
                <p>Cargando menú...</p>
            </div>
        );
    }

    return (
        <div className="gestion-ordenes-container">
            <div className="panel-productos">
                <div className="panel-productos-header">
                    <button
                        onClick={cancelarEdicion}
                        className="boton-volver"
                    >
                        ← Volver a Ventas
                    </button>
                    <h2>{enEdicion ? `Editar orden #${ventaId}.`  : 'Nueva orden.'}</h2>

                    <div className="busqueda-wrapper">
                        <input
                            type="text"
                            placeholder="Buscar platos..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="input-busqueda-platos"
                        />
                    </div>

                    <div className="categorias-filtro">
                        {categorias.map(cat => (
                            <button
                                key={cat}
                                onClick={() => setCategoriaSeleccionada(cat)}
                                className={`boton-categoria-filtro ${
                                    categoriaSeleccionada === cat ? 'activo' : ''
                                }`}
                            >
                                {cat}
                            </button>
                        ))}
                    </div>
                </div>

                <div className="grid-platos">
                    {platosFiltrados.length === 0 ? (
                        <p>No se encontraron platos.</p>
                    ) : (
                        platosFiltrados.map((plato) => (
                            <TarjetaPlato
                                key={plato.id}
                                plato={plato}
                                onClick={() => agregarAlCarrito(plato)}
                            />
                        ))
                    )}
                </div>
            </div>

            <div className="panel-carrito">
                <div className="carrito-header">
                    <h3>🛒 Carrito ({carrito.length})</h3>
                </div>

                <div className="carrito-mesa">
                    <SelectMesa
                        mesas={mesas}
                        textoError={errorMesa}
                        value={mesaSeleccionada}
                        onChange={(e) => {
                            setMesaSeleccionada(e.target.value);
                            setErrorMesa('');
                        }}
                    />
                </div>

                <div className="carrito-items">
                    {carrito.length === 0 ? (
                        <div className="carrito-vacio">
                            <p className="icono-carrito-vacio">🛒</p>
                            <p>Carrito vacío</p>
                            <p className="texto-secundario">Agrega platos del menú</p>
                        </div>
                    ) : (
                        <div className="lista-items-carrito">
                            {carrito.map((item) => (
                                <div key={item.idPlato} className="item-carrito">
                                    <div className="item-carrito-info">
                                        <h4 className="item-nombre">{item.nombre}</h4>
                                        <p className="item-precio-unitario">
                                            {formatearPrecio(item.precio)}
                                        </p>
                                    </div>
                                    <button
                                        onClick={() => eliminarDelCarrito(item.idPlato)}
                                        className="boton-eliminar-item"
                                    >
                                        🗑️
                                    </button>
                                    <div className="item-cantidad-controles">
                                        <button
                                            onClick={() => actualizarCantidad(item.idPlato, -1)}
                                            className="boton-cantidad"
                                        >
                                            -
                                        </button>
                                        <input
                                            type="text"
                                            value={item.cantidad}
                                            readOnly
                                            className="input-cantidad"
                                        />
                                        <button
                                            onClick={() => actualizarCantidad(item.idPlato, 1)}
                                            className="boton-cantidad"
                                        >
                                            +
                                        </button>
                                        <span className="item-subtotal">
                                            {formatearPrecio(item.precio * item.cantidad)}
                                        </span>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                <div className="carrito-propina">
                    <LabelTexto
                        textoLabel="Propina (opcional)"
                        textoError=""
                        nameProp="propina"
                        typeProp="number"
                        extraLabelClass="label-propina"
                        extraInputClass="input-propina"
                        onChangeFunc={(e) => {
                            let num = e.target.value
                            if (num === '' || /^\d+$/.test(num)) {
                                num = num === '' ? 0 : Number(num)
                                setPropina(num)
                            }
                        }}
                        value={propina}
                        inputMode={"numeric"}
                    />
                </div>

                <div className="carrito-totales">
                    <div className="total-row">
                        <span>Subtotal:</span>
                        <span className="total-monto">
                        {formatearPrecio(calcularSubtotal())}
                </span>
                    </div>
                    {propina > 0 && (
                        <div className="total-row">
                            <span>Propina:</span>
                            <span className="total-monto">
                                {formatearPrecio(propina)}
                            </span>
                        </div>
                    )}
                    <div className="total-row total-final">
                        <span>TOTAL:</span>
                        <span className="total-monto-final">
                            {formatearPrecio(calcularTotal())}
                        </span>
                    </div>
                </div>

                <button
                    onClick={enEdicion ? actualizarOrden : crearOrden}
                    disabled={cargando || carrito.length === 0}
                    className={`boton-crear-orden ${
                        cargando || carrito.length === 0 ? 'boton-desactivado' : ''
                    }`}
                >
                    {cargando
                        ? (enEdicion ? 'Actualizando...' : 'Creando...')
                        : (enEdicion ? 'ACTUALIZAR ORDEN' : 'CREAR ORDEN')
                    }
                </button>
            </div>
        </div>
    )
        ;
}