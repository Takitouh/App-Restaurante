import {useEffect, useState} from "react";
import BotonEliminar from "../../../components/BotonEliminar.jsx";
import BotonActualizar from "../../../components/BotonActualizar.jsx";
import CategoriaService from "../../../services/CategoriaService.js";
import LabelCheckbox from "../../../components/LabelCheckbox.jsx";

export default function GestionCategorias() {
    const [categoriasTemporales, setCategoriasTemporales] = useState([{
        id: crypto.randomUUID(),
        nombre: "",
        activo: true,
        errorNombre: ""
    }]);
    const [categoriasViejas, setCategoriasViejas] = useState([])
    const [categoriasObtenidas, setCategoriasObtenidas] = useState(false)
    const [cargando, setCargando] = useState(false)


    // Hook para obtener categorias
    useEffect(() => {
        const categorias = async () => {
            const respuestaCategs = await CategoriaService.obtenerCategorias()
            if (respuestaCategs.length !== 0) {

                setCategoriasViejas(respuestaCategs)
            }
        }

        if (!categoriasObtenidas) {
            setCategoriasObtenidas(true)
            categorias()
        }
    })


    function generarCategoriaTemporal() {
        if (categoriasTemporales.length >= 10) {
            console.warn("Se alcanzo el limite de categorias.")
            return
        }


        const nuevaTarjeta = {
            id: crypto.randomUUID(),
            nombre: "",
            activo: true,
            errorNombre: ""
        };

        setCategoriasTemporales([...categoriasTemporales, nuevaTarjeta]);
    }

    function eliminarCategoriaTemporal(uuid) {
        const nuevasTarjetas = categoriasTemporales.filter(tarjeta => tarjeta.id !== uuid)
        setCategoriasTemporales(nuevasTarjetas)
    }

    return (
        <div className="carta gestion-container">
            <h2>Gestión de categorías</h2>

            <div className="seccion-crear">
                <div className="gestion-header">
                    <h3 className="gestion-subtitulo">Crear categoría</h3>
                    <button type="button" className="boton-crear" onClick={generarCategoriaTemporal}>+</button>
                    <span className={"aviso-platos-msj"}>Maximo 10 categorias a la vez.</span>
                </div>
                <div className="contenedor-categorias-temp">
                    {categoriasTemporales.map(categoriaTarjeta => {
                        return (
                            <div key={categoriaTarjeta.id} className={"categoria-vieja-wrapper"}>

                                <div className="boton-admin-wrapper">
                                    <BotonEliminar id={categoriaTarjeta.id}
                                                   funcionEliminar={eliminarCategoriaTemporal}/>
                                </div>
                                <div className="fila-nombre-activo">
                                    <div className={"inp-wrapper-categoria-nombre"}>
                                        <span className={"error-msj"}>{categoriaTarjeta.errorNombre}</span>
                                        <label className="label-plato label-categoria-nombre"> Nombre
                                            <input
                                                name="nombre-categoria"
                                                className="input-categoria"
                                                onChange={(e) => {
                                                    categoriaTarjeta.nombre = e.target.value
                                                }}
                                            />
                                        </label>
                                    </div>
                                    <div className={"inp-wrapper-categoria-activo"}>
                                        <LabelCheckbox textoLabel={"Activo"}
                                                       extraLabelClass={"label-plato label-activo"}
                                                       nameProp={"activo"}
                                                       typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                       onChangeFunc={(e) => {
                                                           categoriaTarjeta.activo = e.target.checked
                                                       }} defaultChecked={true}/>
                                    </div>
                                </div>
                            </div>
                        )
                    })}
                </div>
                <button type="button" disabled={cargando}
                        className={`boton-crear boton-crear-submit ${cargando ? "boton-desactivado" : ""}`}
                        onClick={async () => {
                            setCargando(true)


                            let invalido = false
                            const categoriasValidadas = categoriasTemporales.map(categTemp => {
                                const nombreVacio = categTemp.nombre === undefined || categTemp.nombre.trim() === "";

                                if (nombreVacio) {
                                    invalido = true
                                }

                                return {
                                    ...categTemp,
                                    errorNombre: nombreVacio ? "El nombre no puede estar vacío." : ""
                                }
                            })

                            const [categoriasTemporalesValidadas, esValidoTemp] = CategoriaService.validarNombreRepetidoCategoriasTemporales(categoriasValidadas)
                            const [categoriasExistentesValidadas, esValidoExis] = CategoriaService.validarNombreRepetidoCategoriasExistentes(categoriasViejas, categoriasTemporalesValidadas)

                            if (invalido || esValidoTemp || esValidoExis) {
                                setCategoriasTemporales(categoriasExistentesValidadas)
                                setCargando(false)
                                return
                            }

                            console.log("Categs validadas: " + categoriasValidadas)
                            const categoriasCreadas = await CategoriaService.crearCategorias(categoriasValidadas)

                            setCategoriasTemporales([{
                                id: crypto.randomUUID(),
                                nombre: "",
                                activo: true,
                                errorNombre: ""
                            }])
                            setCategoriasViejas([...categoriasViejas, ...categoriasCreadas])
                            setCargando(false)
                        }}>
                    {cargando ? "Espera..." : "Crear"}
                </button>
            </div>

            <div className="seccion-existentes">
                <h3 className="gestion-subtitulo">Categorías existentes</h3>
                <div className="contenedor-categorias-viejas">
                    {categoriasViejas.map(categoriaVieja => {
                        return (
                            <div key={categoriaVieja.id} className="categoria-vieja-wrapper">
                                <div className="boton-admin-wrapper">
                                    <BotonEliminar id={categoriaVieja.id}
                                                   funcionEliminar={async () => {
                                                       if (!confirm("¿Esta seguro de eliminar esta categoria?")) {
                                                           return
                                                       }

                                                       if (categoriaVieja.hayPlatos) {
                                                           alert("No se pudo eliminar la categoria," +
                                                               " elimine o cambie de categoria los platos asociados a esta categoria.")
                                                           return
                                                       }

                                                       const respuesta = await CategoriaService.eliminarCategoria(categoriaVieja.id)

                                                       if (respuesta) {
                                                           const categoriasViejasEditadas = categoriasViejas.filter(categoria => categoria.id !== categoriaVieja.id)
                                                           setCategoriasViejas(categoriasViejasEditadas)
                                                       }
                                                   }}/>
                                    <BotonActualizar id={categoriaVieja.id}
                                                     funcionActualizar={async () => {
                                                         if (!categoriaVieja.dirty) {
                                                             console.warn("Sin cambios para editar categoria.")
                                                             return
                                                         }

                                                         let invalido = false
                                                         if (categoriaVieja) {
                                                             const nombreVacio = categoriaVieja.nombre.trim() === ""
                                                             categoriaVieja.errorNombre = nombreVacio ? "El nombre no puede estar vacio." : ""
                                                             invalido = nombreVacio
                                                         }

                                                         const listaCategoriasViejas = categoriasViejas.filter(categ => categ.id !== categoriaVieja.id).map(categ => {
                                                             return categ
                                                         })

                                                         const [[categoriaViejaValidada], esValido] = CategoriaService.validarNombreRepetidoCategoriasExistentes(listaCategoriasViejas, [categoriaVieja])
                                                         const categoriasRender = [...categoriasViejas]
                                                         categoriaVieja.dirty = false

                                                         setCategoriasViejas(categoriasRender)
                                                         if (invalido || esValido) {
                                                             return
                                                         }

                                                         const respuesta = await CategoriaService.actualizarCategoria(categoriaVieja.id, categoriaVieja)
                                                     }}/>
                                </div>
                                <div className={"fila-nombre-activo"}>
                                    <div className="inp-wrapper-categoria-nombre">
                                        <span className={"error-msj"}>{categoriaVieja.errorNombre}</span>
                                        <label className="label-plato label-categoria-nombre">
                                            Nombre
                                            <input
                                                name="nombre-categoria"
                                                className="input-categoria"
                                                defaultValue={categoriaVieja.nombre}
                                                onChange={(e) => {
                                                    categoriaVieja.nombre = e.target.value
                                                    categoriaVieja.dirty = true
                                                }}
                                            />
                                        </label>
                                    </div>
                                    <div className={"inp-wrapper-categoria-activo"}>
                                        <LabelCheckbox textoLabel={"Activo"}
                                                       extraLabelClass={"label-plato label-activo"}
                                                       nameProp={"activo"}
                                                       typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                                       onChangeFunc={(e) => {
                                                           console.log(categoriaVieja)
                                                           categoriaVieja.activo = e.target.checked
                                                           categoriaVieja.dirty = true

                                                       }} defaultChecked={categoriaVieja.activo}/>
                                    </div>
                                </div>
                            </div>
                        )
                    })}
                </div>
            </div>
        </div>
    )
}
