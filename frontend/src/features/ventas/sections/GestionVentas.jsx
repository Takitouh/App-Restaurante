import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useEffectVentas } from "../hooks/useEffectVentas.js";
import BotonConfirmarVenta from "../elements/BotonConfirmarVenta.jsx";
import BotonEditarVenta from "../elements/BotonEditarVenta.jsx";
import BotonCancelarVenta from "../elements/BotonCancelarVenta.jsx";
import BotonNuevaVenta from "../elements/BotonNuevaVenta.jsx";
import BotonDividirVenta from "../elements/BotonDividirVenta.jsx";
import VentaService from "../../../services/VentaService.js";

export default function GestionVentas() {
    const [ventasPendientes, setVentasPendientes] = useState([]);
    const navigate = useNavigate();

    useEffectVentas(navigate, setVentasPendientes);

    const obtenerTiempoOrdenCreada = (timestamp) => {
        const ahora = new Date().getTime();
        const creadoEn = new Date(timestamp).getTime();
        const minutos = Math.floor((ahora - creadoEn) / 60000);

        if (minutos < 1) return 'Recién creada';

        return `${minutos} min`;
    };

    const colorOrdenSegunTiempo = (timestamp) => {
        const ahora = new Date().getTime();
        const creadoEn = new Date(timestamp).getTime();
        const minutos = Math.floor((ahora - creadoEn) / 60000);

        if (minutos < 15) return 'venta-card-verde';
        if (minutos < 30) return 'venta-card-amarillo';
        return 'venta-card-rojo';
    };

    const formatearPrecio = (precio) => {
        return `$${Number(precio).toLocaleString('es-CO')}`;
    };

    const handleDividir = (venta) => {
        localStorage.setItem("idVenta", venta.id);
        navigate('/ventas/dividir-orden', {
            state: {
                venta: venta
            }
        })
    }

    // Info guardada en localStorage para redundancia y en estado para el manejo principal
    const handleEditar = (venta) => {
        localStorage.setItem('ventaEnEdicion', JSON.stringify(venta));

        navigate('/ventas/orden', {
            state: {
                ventaEditar: venta,
                enEdicion: true
            }
        });
    };

    const handleConfirmar = async (id) => {
        if (!confirm(`¿Está seguro de confirmar la venta #${id}?`)) {
            return;
        }

        const respuesta = await VentaService.confirmarOrdenVenta(id);

        if (respuesta) {
            setVentasPendientes(ventasPendientes.filter(venta => venta.id !== id));
        }
    };

    const handleCancelar = async (id) => {
        if (!confirm(`¿Está seguro de cancelar la venta #${id}?`)) {
            return;
        }

        const respuesta = await VentaService.eliminar(id);

        if (respuesta) {
            setVentasPendientes(ventasPendientes.filter(venta => venta.id !== id));
        }
    };

    return (
        <div className="carta gestion-container">
            <div className="ventas-header-principal">
                <div>
                    <h2>Ventas Pendientes</h2>
                    <p className="ventas-contador">
                        {ventasPendientes.length} {ventasPendientes.length === 1 ? 'orden' : 'órdenes'} en espera
                    </p>
                    <p className="ventas-contador">
                        Refrescando cada 15 segundos...
                    </p>
                </div>
                <BotonNuevaVenta onClick={() => navigate('/ventas/orden')} />
            </div>

            <div className="contenedor-ventas-pendientes">
                {ventasPendientes.length === 0 ? (
                    <div className="mensaje-sin-ventas">
                        <p className="icono-vacio">📋</p>
                        <p className="texto-principal">No hay ventas pendientes</p>
                        <p className="texto-secundario">Las nuevas órdenes aparecerán aquí</p>
                    </div>
                ) : (
                    <div className="grid-ventas">
                        {ventasPendientes.map(venta => (
                            <div
                                key={venta.id}
                                className={`venta-wrapper ${colorOrdenSegunTiempo(venta.creadoEn)}`}
                            >
                                <div className="venta-header">
                                    <div>
                                        <h3 className="venta-numero">Orden #{venta.id}</h3>
                                        <div className="venta-info-secundaria">
                                            <span className="venta-tiempo">
                                                 {obtenerTiempoOrdenCreada(venta.creadoEn)}
                                            </span>
                                            <span className="venta-mesa">
                                                Mesa: {venta.numMesa}
                                            </span>
                                        </div>
                                    </div>
                                    <span className="venta-badge-estado">PENDIENTE</span>
                                </div>

                                <div className="venta-items">
                                    {venta.detalles.map((detalle) => (
                                        <div key={detalle.idDetalle} className="venta-item">
                                            <span className="item-cantidad-nombre">
                                                {detalle.cantidad}x {detalle.nombrePlato}
                                            </span>
                                            <span className="item-precio">
                                                {formatearPrecio(detalle.subTotal)}
                                            </span>
                                        </div>
                                    ))}
                                </div>

                                <div className="venta-total-wrapper">
                                    <div className="venta-total">
                                        <span className="propina-label">Propina:</span>
                                        <span className="propina-monto">
                                            {formatearPrecio(venta.propina)}
                                        </span>
                                    </div>

                                    <div className="venta-total">
                                        <span className="total-label">Total:</span>
                                        <span className="total-monto">
                                            {formatearPrecio(venta.total)}
                                        </span>
                                    </div>
                                </div>

                                <div className="venta-botones">
                                    <BotonConfirmarVenta
                                        id={venta.id}
                                        funcionConfirmar={() => handleConfirmar(venta.id)}
                                    />
                                    <div className="botones-secundarios">
                                        <BotonEditarVenta
                                            id={venta.id}
                                            funcionEditar={() => handleEditar(venta)}
                                        />
                                        <BotonCancelarVenta
                                            id={venta.id}
                                            funcionCancelar={() => handleCancelar(venta.id)}
                                        />
                                        <BotonDividirVenta funcionDividir={() => handleDividir(venta)} />

                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}