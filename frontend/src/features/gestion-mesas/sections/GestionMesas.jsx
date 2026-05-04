import {useEffect, useState} from 'react';
import MesaService from '../../../services/MesaService.js';
import BotonEliminar from "../../../components/BotonEliminar.jsx";
import BotonActualizar from '../../../components/BotonActualizar.jsx'
import LabelTexto from '../../../components/LabelTexto.jsx';
import LabelCheckbox from "../../../components/LabelCheckbox.jsx";
import PaginationNavBar from "../../gestion-platos/elements/PaginationNavBar.jsx";
import {useNavigate, useSearchParams} from "react-router-dom";
import useEffectMesas from "../hooks/useEffectMesas.js";

export default function GestionMesas() {
    const [mesasTemporales, setMesasTemporales] = useState([{
        id: crypto.randomUUID(),
        numMesa: "",
        activo: true,
        errorNumMesa: ""
    }]);
    const [mesasViejas, setMesasViejas] = useState([]);
    const [cargando, setCargando] = useState(false);
    const [mesasPagination, setMesasPagination] = useState(null)
    const [searchParams, setSearchParams] = useSearchParams()
    const navigate = useNavigate()
    let numPagina = 1
    numPagina = searchParams.get("page")
    numPagina = numPagina ? numPagina : 1

    const hooks = {
        setSearchParams,
        setMesasViejas,
        setMesasPagination,
        navigate
    }
    useEffectMesas(numPagina, hooks)

    function generarMesaTemporal() {
        if (mesasTemporales.length >= 10) {
            console.warn("Se alcanzó el límite de mesas.");
            return;
        }

        const nuevaTarjeta = {
            id: crypto.randomUUID(),
            numMesa: "",
            activo: true,
            errorNumMesa: ""
        };

        setMesasTemporales([...mesasTemporales, nuevaTarjeta]);
    }

    function eliminarMesaTemporal(uuid) {
        const nuevasTarjetas = mesasTemporales.filter(tarjeta => tarjeta.id !== uuid);
        setMesasTemporales(nuevasTarjetas);
    }

    return (
        <div className="carta gestion-container">
            <h2>Gestión de mesas</h2>

            <div className="seccion-crear">
                <div className="gestion-header">
                    <h3 className="gestion-subtitulo">Crear mesa</h3>
                    <button type="button" className="boton-crear" onClick={generarMesaTemporal}>+</button>
                    <span className={"aviso-platos-msj"}>Máximo 10 mesas a la vez.</span>
                </div>
                <div className="contenedor-categorias-temp">
                    {mesasTemporales.map(mesaTarjeta => {
                        return (
                            <div key={mesaTarjeta.id} className={"categoria-vieja-wrapper"}>
                                <div className="boton-admin-wrapper">
                                    <BotonEliminar
                                        id={mesaTarjeta.id}
                                        funcionEliminar={eliminarMesaTemporal}
                                    />
                                </div>
                                <div className="fila-nombre-activo">
                                    <div className={"fila-nombre-precio"}>
                                        <LabelTexto
                                            textoLabel="Número de Mesa"
                                            textoError={mesaTarjeta.errorNumMesa}
                                            nameProp="num-mesa"
                                            typeProp="text"
                                            extraLabelClass="label-mesa"
                                            extraInputClass="input-num-mesa"
                                            onChangeFunc={(e) => {
                                                mesaTarjeta.numMesa = e.target.value;
                                            }}
                                        />
                                        <LabelCheckbox textoLabel={"Activo"}
                                                       extraLabelClass={"label-plato label-activo"}
                                                       nameProp={"activo"}
                                                       typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                       onChangeFunc={(e) => {
                                                           mesaTarjeta.activo = e.target.checked
                                                       }} defaultChecked={true}/>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
                <button
                    type="button"
                    disabled={cargando}
                    className={`boton-crear boton-crear-submit ${cargando ? "boton-desactivado" : ""}`}
                    onClick={async () => {
                        setCargando(true);

                        let invalido = false;
                        const mesasValidadas = mesasTemporales.map(mesaTemp => {
                            const numMesaVacio = mesaTemp.numMesa === undefined || mesaTemp.numMesa.trim() === "";
                            const numMesaLargo = mesaTemp.numMesa.length > 30;

                            if (numMesaVacio || numMesaLargo) {
                                invalido = true;
                            }

                            let mensajeError = "";
                            if (numMesaVacio) {
                                mensajeError = "El número de mesa no puede estar vacío.";
                            } else if (numMesaLargo) {
                                mensajeError = "El número de mesa no puede exceder 30 caracteres.";
                            }

                            return {
                                ...mesaTemp,
                                errorNumMesa: mensajeError
                            };
                        });

                        if (invalido) {
                            setMesasTemporales(mesasValidadas);
                            setCargando(false);
                            return;
                        }

                        console.log("Mesas validadas: ", mesasValidadas);
                        const mesasCreadas = await MesaService.crear(mesasValidadas);

                        console.log(mesasCreadas)
                        if (mesasCreadas.status === 409) {
                            const mesasConflicto = mesasValidadas.map(m => {
                                if (m.numMesa === mesasCreadas.numMesa) {
                                    return {
                                        ...m,
                                        errorNumMesa: "Este numero de mesa ya le pertenece a otra"
                                    }
                                }
                                return m
                            })
                            setMesasTemporales(mesasConflicto)
                        } else {
                            setMesasTemporales([{
                                id: crypto.randomUUID(),
                                numMesa: "",
                                activo: true,
                                errorNumMesa: ""
                            }]);
                            setMesasViejas([...mesasViejas, ...mesasCreadas]);
                        }

                        setCargando(false);
                    }}
                >
                    {cargando ? "Espera..." : "Crear"}
                </button>
            </div>

            <div className="seccion-existentes">
                <h3 className="gestion-subtitulo">Mesas existentes</h3>
                <div className="contenedor-categorias-viejas">
                    {mesasViejas.map(mesaVieja => {
                        return (
                            <div key={mesaVieja.id} className="categoria-vieja-wrapper">
                                <div className="boton-admin-wrapper">
                                    <BotonEliminar
                                        id={mesaVieja.id}
                                        funcionEliminar={async () => {
                                            if (!confirm("¿Está seguro de eliminar esta mesa?")) {
                                                return;
                                            }

                                            const respuesta = await MesaService.eliminar(mesaVieja.id);

                                            if (respuesta) {
                                                const mesasViejasEditadas = mesasViejas.filter(mesa => mesa.id !== mesaVieja.id);
                                                setMesasViejas(mesasViejasEditadas);
                                            }
                                        }}
                                    />
                                    <BotonActualizar
                                        id={mesaVieja.id}
                                        funcionActualizar={async () => {
                                            if (!mesaVieja.dirty) {
                                                console.warn("Sin cambios para editar mesa.");
                                                return;
                                            }

                                            let invalido = false;
                                            if (mesaVieja) {
                                                console.log(mesaVieja)
                                                const numMesaVacio = mesaVieja.numMesa.toString().trim() === "";
                                                const numMesaLargo = mesaVieja.numMesa.toString().length > 30;

                                                let mensajeError = "";
                                                if (numMesaVacio) {
                                                    mensajeError = "El número de mesa no puede estar vacío.";
                                                    invalido = true;
                                                } else if (numMesaLargo) {
                                                    mensajeError = "El número de mesa no puede exceder 30 caracteres.";
                                                    invalido = true;
                                                }

                                                mesaVieja.errorNumMesa = mensajeError;
                                            }

                                            const mesasRender = [...mesasViejas];
                                            mesaVieja.dirty = false;

                                            setMesasViejas(mesasRender);
                                            if (invalido) {
                                                return;
                                            }

                                            const respuesta = await MesaService.actualizar(mesaVieja.id, mesaVieja);

                                            if (respuesta.status === 409) {
                                                const mesasConflicto = mesasViejas.map(m => {
                                                    if (m.numMesa === respuesta.numMesa) {
                                                        return {
                                                            ...m,
                                                            errorNumMesa: "Este numero de mesa ya le pertenece a otra"
                                                        }
                                                    }
                                                    return m
                                                })
                                                setMesasViejas(mesasConflicto)
                                            } else if(respuesta.status !== 200){
                                                alert("Hubo un error, no se pudo actualizar la mesa.")
                                            } else {
                                                alert("Mesa actualizada.")
                                            }
                                        }}
                                    />
                                </div>
                                <div className={"fila-nombre-activo"}>
                                    <div className="fila-nombre-precio">
                                        <LabelTexto
                                            textoLabel="Número de Mesa"
                                            textoError={mesaVieja.errorNumMesa}
                                            nameProp="num-mesa"
                                            typeProp="text"
                                            extraLabelClass="label-mesa"
                                            extraInputClass="input-num-mesa"
                                            defaultValue={mesaVieja.numMesa}
                                            onChangeFunc={(e) => {
                                                mesaVieja.numMesa = e.target.value;
                                                mesaVieja.dirty = true;
                                            }}
                                        />
                                        <LabelCheckbox textoLabel={"Activo"}
                                                       extraLabelClass={"label-plato label-activo"}
                                                       nameProp={"activo"}
                                                       typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                       onChangeFunc={(e) => {
                                                           mesaVieja.activo = e.target.checked
                                                           mesaVieja.dirty = true
                                                       }} defaultChecked={mesaVieja.activo}/>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
            </div>
            <PaginationNavBar pagination={mesasPagination} url={"/admin/mesas?page="}/>
        </div>
    );
}