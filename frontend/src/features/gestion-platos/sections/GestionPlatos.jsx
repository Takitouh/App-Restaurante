import {useState} from "react";
import BotonEliminar from "../../../components/BotonEliminar.jsx";
import BotonActualizar from "../../../components/BotonActualizar.jsx";
import SelectCategorias from "../elements/SelectCategorias.jsx";
import LabelImagen from "../../../components/LabelImagen.jsx";
import LabelTexto from "../../../components/LabelTexto.jsx";
import LabelCheckbox from "../../../components/LabelCheckbox.jsx";
import LabelTextArea from "../../../components/LabelTextArea.jsx";
import PlatosService from "../../../services/PlatosService.js";
import {useNavigate} from "react-router-dom";
import PaginationNavBar from "../elements/PaginationNavBar.jsx";
import {useEffectCategorias} from "../hooks/useEffectCategorias.js";
import {useEffectPlatos} from "../hooks/useEffectPlatos.js";
import BusquedaPlatoNavBar from "../elements/BusquedaPlatoNavBar.jsx";

export default function GestionPlatos() {
    const [platosNuevos, setPlatosNuevos] = useState([{
        id: crypto.randomUUID(),
        nombre: "",
        precio: 0,
        descripcion: "",
        activo: true,
        img: null,
        idCategoria: null,
        errorNombre: "",
        errorPrecio: "",
        errorDescripcion: "",
        errorImg: "",
        errorIdCategoria: ""
    }]);
    const [platosViejos, setPlatosViejos] = useState([])

    const [categoriasViejas, setCategoriasViejas] = useState([])
    const [cargando, setCargando] = useState(false)
    const [platosPaginacion, setPlatosPaginacion] = useState(null)

    const [categoriaFiltro, setCategoriaFiltro] = useState("")
    const navigate = useNavigate()

    useEffectCategorias(navigate, setCategoriasViejas)
    useEffectPlatos(navigate, setPlatosViejos, setPlatosPaginacion, categoriaFiltro)

    function generarPlatoTemporal() {
        if (platosNuevos.length >= 10) {
            console.warn("Se alcanzo el limite de platos.")
            return
        }
        const nuevaTarjeta = {
            id: crypto.randomUUID(),
            nombre: "",
            precio: 0,
            descripcion: "",
            activo: true,
            img: null,
            idCategoria: null,
            errorNombre: "",
            errorPrecio: "",
            errorDescripcion: "",
            errorImg: "",
            errorIdCategoria: ""
        };

        setPlatosNuevos([...platosNuevos, nuevaTarjeta]);
    }

    function eliminarPlatoTemporal(uuid) {
        const nuevasTarjetas = platosNuevos.filter(tarjeta => tarjeta.id !== uuid)
        setPlatosNuevos(nuevasTarjetas)
    }

    return (
        <div className="carta gestion-container">
            <h2 className="gestion-header">Gestión de platos</h2>

            <div className="seccion-crear">
                <div className={"gestion-header"}>
                    <h3 className="gestion-subtitulo">Crear plato</h3>
                    <button type="button" className="boton-crear" onClick={generarPlatoTemporal}>+</button>
                    <span className={"aviso-platos-msj"}>Maximo 10 platos a la vez.</span>
                </div>
                <div className="contenedor-inputs">
                    {platosNuevos.map(platoTemp => {
                        return (
                            <div key={platoTemp.id} className="plato-viejo-wrapper">
                                <div className="boton-admin-wrapper">
                                    <BotonEliminar id={platoTemp.id}
                                                   funcionEliminar={() => eliminarPlatoTemporal(platoTemp.id)}/>

                                </div>
                                <div className="plato-viejo-contenido">
                                    <div className="fila-nombre-precio">
                                        <LabelTexto textoLabel={"Nombre"} textoError={platoTemp.errorNombre}
                                                    extraLabelClass={"label-plato label-nombre"}
                                                    nameProp={"precio"}
                                                    typeProp={"text"} extraInputClass={"input-plato"} onChangeFunc={
                                            (e) => {
                                                platoTemp.nombre = e.target.value
                                            }}/>

                                        <LabelTexto textoLabel={"Precio"} textoError={platoTemp.errorPrecio}
                                                    extraLabelClass={"label-plato label-precio"}
                                                    nameProp={"precio"}
                                                    typeProp={"number"} extraInputClass={"input-plato"} onChangeFunc={
                                            (e) => {
                                                platoTemp.precio = e.target.value
                                            }}/>
                                    </div>
                                    <div className="fila-descripcion-activo">
                                        <LabelTextArea textoLabel={"Descripcion"}
                                                       textoError={platoTemp.errorDescripcion}
                                                       nameProp={"descripcion"}
                                                       extraLabelClass={"label-plato label-descripcion"}
                                                       extraInputClass={"textarea-descripcion"}
                                                       onChangeFunc={(e) => platoTemp.descripcion = e.target.value}
                                        />

                                        <LabelCheckbox textoLabel={"Activo"}
                                                       extraLabelClass={"label-plato label-activo"}
                                                       nameProp={"activo"}
                                                       typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                       onChangeFunc={
                                                           (e) => {
                                                               platoTemp.activo = e.target.checked
                                                           }}
                                                       defaultChecked={true}
                                        />
                                    </div>
                                    <div className="fila-categoria-imagen">
                                        <SelectCategorias categorias={categoriasViejas}
                                                          textoError={platoTemp.errorIdCategoria} plato={platoTemp}
                                                          onChange={
                                                              (e) => {
                                                                  platoTemp.idCategoria = e.target.value
                                                              }
                                                          }
                                        />
                                        <LabelImagen textoError={platoTemp.errorImg} plato={platoTemp}/>
                                    </div>
                                </div>
                            </div>
                        )
                    })}
                </div>
                <button type="button"
                        className={`boton-crear boton-crear-submit ${cargando ? "boton-desactivado" : ""}`}
                        onClick={async () => {
                            setCargando(true)
                            let invalido = false

                            const platosValidados = platosNuevos.map(platoNuevo => {
                                const platoValidado = PlatosService.validarCamposPlato(platoNuevo)
                                if (platoValidado[1]) {
                                    invalido = true
                                }
                                return platoValidado[0]
                            })

                            if (invalido) {
                                setCargando(false)
                                setPlatosNuevos(platosValidados)
                                return
                            }

                            const respuestaPlatos = await PlatosService.crearPlatos(platosValidados)

                            if (respuestaPlatos.status === 409) {
                                const platosConflicto = platosValidados.map(p => {
                                    if (p.nombre === respuestaPlatos.nombre) {
                                        return {
                                            ...p,
                                            errorNombre: "Este nombre le pertenece a un plato existente."
                                        }
                                    }
                                    return p
                                })
                                setPlatosNuevos(platosConflicto)
                            } else {
                                setPlatosNuevos([{
                                    id: crypto.randomUUID(),
                                    nombre: "",
                                    precio: 0,
                                    descripcion: "",
                                    activo: true,
                                    img: null,
                                    idCategoria: null,
                                    errorNombre: "",
                                    errorPrecio: "",
                                    errorDescripcion: "",
                                    errorImg: "",
                                    errorIdCategoria: ""
                                }])
                                setPlatosViejos([...platosViejos, ...respuestaPlatos])
                            }

                            setCargando(false)
                        }}>
                    {cargando ? "Espera..." : "Crear"}
                </button>
            </div>

            <div className="seccion-existentes">
                <h3 className="gestion-subtitulo">Platos existentes</h3>
                <div className={"wrapper-busqueda-platos"}>
                    <BusquedaPlatoNavBar setPlatosViejos={setPlatosViejos}/>
                    <SelectCategorias textoError={""}
                                      categorias={categoriasViejas} plato={null}
                                      onChange={
                                          (e) => {
                                              setCategoriaFiltro(e.target.value)
                                              console.log(e.target.value)
                                          }
                                      }
                    />
                </div>
                <div className="contenedor-platos-viejos">
                    {
                        platosViejos.length === 0 ? <div>No se encontraron platos, seleccione una categoria o seleccione una pagina de abajo.</div> :
                            platosViejos.map(platoViejo => {
                                return (
                                    <div key={platoViejo.id} className="plato-viejo-wrapper">
                                        <div className="boton-admin-wrapper">
                                            <BotonEliminar id={platoViejo.id}
                                                           funcionEliminar={() => {
                                                               if (!confirm("Esta seguro de eliminar este plato?")) {
                                                                   return
                                                               }
                                                               const respuesta = PlatosService.eliminarPlato(platoViejo.id)
                                                               if (respuesta) {
                                                                   const platosViejosEditados = platosViejos.filter(plato => plato.id !== platoViejo.id)
                                                                   setPlatosViejos(platosViejosEditados)
                                                               }
                                                           }}/>
                                            <BotonActualizar id={platoViejo.id} funcionActualizar={async () => {
                                                if (!platoViejo.dirty) {
                                                    console.warn("Sin cambios en el plato para editar.")
                                                    return
                                                }

                                                platoViejo.dirty = false
                                                let invalido = false
                                                const nombreVacio = platoViejo.nombre.trim() === ""
                                                const precioVacio = platoViejo.precio <= 0
                                                const descripVacia = platoViejo.descripcion.trim() === ""

                                                if (nombreVacio || precioVacio || descripVacia) {
                                                    invalido = true
                                                }

                                                let platosConflicto = platosViejos.map(p => {
                                                    if (platoViejo.id === p.id) {
                                                        return {
                                                            ...p,
                                                            errorNombre: nombreVacio ? "El nombre no puede estar vacío." : "",
                                                            errorPrecio: precioVacio ? "Precio invalido." : "",
                                                            errorDescripcion: descripVacia ? "La descripcion no puede estar vacia." : ""
                                                        }
                                                    }
                                                    return p
                                                })

                                                if (invalido) {
                                                    setPlatosViejos(platosConflicto)
                                                    return
                                                }

                                                const respuestaPlatos = await PlatosService.actualizarPlato(platoViejo.id, platoViejo, platoViejo.img)
                                                if (respuestaPlatos.status === 409) {
                                                    platosConflicto = platosViejos.map(p => {
                                                        if (p.nombre === respuestaPlatos.nombre) {
                                                            return {
                                                                ...p,
                                                                errorNombre: "Este nombre le pertenece a un plato existente."
                                                            }
                                                        }
                                                        return p
                                                    })
                                                }
                                                setPlatosViejos(platosConflicto)

                                            }}/>
                                        </div>
                                        <div className="plato-viejo-contenido">
                                            <div className="fila-nombre-precio">
                                                <LabelTexto textoLabel={"Nombre"} textoError={platoViejo.errorNombre}
                                                            extraLabelClass={"label-plato label-nombre"}
                                                            nameProp={"precio"}
                                                            typeProp={"text"} extraInputClass={"input-plato"}
                                                            onChangeFunc={
                                                                (e) => {
                                                                    platoViejo.nombre = e.target.value
                                                                    platoViejo.dirty = true
                                                                }} defaultValue={platoViejo.nombre}/>

                                                <LabelTexto textoLabel={"Precio"} textoError={platoViejo.errorPrecio}
                                                            extraLabelClass={"label-plato label-precio"}
                                                            nameProp={"precio"}
                                                            typeProp={"number"} extraInputClass={"input-plato"}
                                                            onChangeFunc={
                                                                (e) => {
                                                                    platoViejo.precio = e.target.value
                                                                    platoViejo.dirty = true
                                                                }} defaultValue={platoViejo.precio}/>

                                            </div>
                                            <div className="fila-descripcion-activo">
                                                <LabelTextArea textoLabel={"Descripcion"}
                                                               textoError={platoViejo.errorDescripcion}
                                                               nameProp={"descripcion"}
                                                               extraLabelClass={"label-plato label-descripcion"}
                                                               extraInputClass={"textarea-descripcion"}
                                                               onChangeFunc={(e) => {
                                                                   platoViejo.descripcion = e.target.value
                                                                   platoViejo.dirty = true
                                                               }}
                                                               defaultValue={platoViejo.descripcion}/>

                                                <LabelCheckbox textoLabel={"Activo"}
                                                               extraLabelClass={"label-plato label-activo"}
                                                               nameProp={"activo"}
                                                               typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                               onChangeFunc={
                                                                   (e) => {
                                                                       platoViejo.activo = e.target.checked
                                                                       platoViejo.dirty = true
                                                                   }}
                                                               defaultChecked={platoViejo.activo}/>
                                            </div>
                                            <div className="fila-categoria-imagen">
                                                <SelectCategorias textoError={platoViejo.errorIdCategoria}
                                                                  categorias={categoriasViejas} plato={platoViejo}
                                                                  onChange={
                                                                      (e) => {
                                                                          platoViejo.idCategoria = e.target.value
                                                                          platoViejo.dirty = true
                                                                      }
                                                                  }
                                                />
                                                <LabelImagen textoError={platoViejo.errorImg} plato={platoViejo}/>
                                            </div>
                                        </div>
                                    </div>
                                )
                            })}
                </div>
            </div>
            <PaginationNavBar pagination={platosPaginacion} url={"/admin/menu/platos?page="}/>
        </div>
    )
}
