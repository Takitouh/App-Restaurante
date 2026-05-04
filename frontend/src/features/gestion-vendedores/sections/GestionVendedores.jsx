import {useState} from "react";
import {useNavigate, useSearchParams} from "react-router-dom";
import BotonEliminar from "../../../components/BotonEliminar.jsx";
import BotonActualizar from "../../../components/BotonActualizar.jsx";
import LabelTexto from "../../../components/LabelTexto.jsx";
import PaginationNavBar from "../../gestion-platos/elements/PaginationNavBar.jsx";
import {useEffectVendedores} from "../hooks/useEffectVendedores.js";
import VendedorService from "../../../services/VendedorService.js";
import LabelCheckbox from "../../../components/LabelCheckbox.jsx";
import SelectEstado from "../elements/SelectEstado.jsx";
import VendedorExistenteCard from "../elements/VendedorExistenteCard.jsx";

// Plantilla base para un vendedor nuevo, centralizada para evitar repetición
const plantillaVendedorNuevo = () => ({
    id: crypto.randomUUID(),
    nombre: "",
    password: "",
    confirmPassword: "",
    activo: true,
    errorNombre: "",
    errorPassword: ""
});

export default function GestionVendedores() {
    const [vendedoresNuevos, setVendedoresNuevos] = useState([plantillaVendedorNuevo()]);
    const [vendedoresViejos, setVendedoresViejos] = useState([]);
    const [cargando, setCargando] = useState(false);
    const [vendedoresPaginacion, setVendedoresPaginacion] = useState(null);
    const [estado, setEstado] = useState("ACTIVO");
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

    const numPagina = searchParams.get("page") ? parseInt(searchParams.get("page")) : 1;

    useEffectVendedores(numPagina, navigate, setVendedoresViejos, setVendedoresPaginacion, estado);

    function generarVendedorTemporal() {
        if (vendedoresNuevos.length >= 10) {
            console.warn("Se alcanzó el límite de vendedores.");
            return;
        }
        setVendedoresNuevos([...vendedoresNuevos, plantillaVendedorNuevo()]);
    }

    function eliminarVendedorTemporal(uuid) {
        setVendedoresNuevos(vendedoresNuevos.filter(v => v.id !== uuid));
    }

    function validarVendedorNuevo(vendedor) {
        let errorNombre = "";
        let errorPassword = "";

        if (!vendedor.nombre || vendedor.nombre.trim() === "") {
            errorNombre = "El nombre del vendedor no puede estar vacío.";
        } else if (vendedor.nombre.length > 100) {
            errorNombre = "El nombre no puede exceder 100 caracteres.";
        }

        if (!vendedor.password || vendedor.password.trim() === "") {
            errorPassword = "La contraseña no puede estar vacía.";
        } else if (vendedor.password.length < 5) {
            errorPassword = "La contraseña debe tener mínimo 5 caracteres.";
        } else if (vendedor.password !== vendedor.confirmPassword) {
            errorPassword = "Las contraseñas no coinciden.";
        }

        return {...vendedor, errorNombre, errorPassword};
    }

    function validarVendedorViejo(vendedor) {
        let errorNombre = "";
        let errorPassword = "";

        if (!vendedor.nombre || vendedor.nombre.trim() === "") {
            errorNombre = "El nombre del vendedor no puede estar vacío.";
        } else if (vendedor.nombre.length > 100) {
            errorNombre = "El nombre no puede exceder 100 caracteres.";
        }

        // Contraseña solo se valida si el usuario escribió algo (es opcional en edición)
        if (vendedor.password && vendedor.password.trim() !== "") {
            if (vendedor.password.length < 5) {
                errorPassword = "La contraseña debe tener mínimo 5 caracteres.";
            } else if (vendedor.password !== vendedor.confirmPassword) {
                errorPassword = "Las contraseñas no coinciden.";
            }
        }

        return {...vendedor, errorNombre, errorPassword};
    }

    async function recargarVendedores(pagina = 0, estado) {
        const respuesta = await VendedorService.obtenerTodos(pagina, estado);
        if (respuesta.status === 200) {
            // Spring Page: el array real está en respuesta.content.content
            const paginaData = respuesta.content;
            const lista = Array.isArray(paginaData?.content) ? paginaData.content : [];
            setVendedoresViejos(lista.map(v => ({
                ...v,
                password: "",
                confirmPassword: "",
                errorNombre: "",
                errorPassword: ""
            })));
            setVendedoresPaginacion(paginaData);
        }
    }

    return (
        <div className="carta gestion-container gestion-vendedores">
            <h2 className="gestion-header">Gestión de vendedores</h2>

            {/* ── Sección crear ── */}
            <div className="seccion-crear">
                <div className="gestion-header">
                    <h3 className="gestion-subtitulo">Crear vendedor</h3>
                    <button type="button" className="boton-crear" onClick={generarVendedorTemporal}>+</button>
                    <span className="aviso-platos-msj">Máximo 10 vendedores a la vez.</span>
                </div>

                <div className="contenedor-categorias-temp vendedores-grid vendedores-grid--temp">
                    {vendedoresNuevos.map(vendedorTemp => (
                        <div key={vendedorTemp.id}
                             className="categoria-vieja-wrapper vendedor-card vendedor-card--nuevo">
                            <div className="boton-admin-wrapper">
                                <BotonEliminar
                                    id={vendedorTemp.id}
                                    funcionEliminar={() => eliminarVendedorTemporal(vendedorTemp.id)}
                                />
                            </div>

                            <div className="fila-nombre-activo vendedor-fila">
                                <LabelTexto
                                    textoLabel="Nombre"
                                    textoError={vendedorTemp.errorNombre}
                                    nameProp="nombre"
                                    typeProp="text"
                                    extraLabelClass="label-plato vendedor-label"
                                    extraInputClass="input-plato input-vendedor"
                                    onChangeFunc={(e) => {
                                        vendedorTemp.nombre = e.target.value;
                                    }}
                                />

                                <LabelCheckbox textoLabel={"Activo"}
                                               extraLabelClass={"label-checkbox-wrapper vendedor-checkbox-wrapper"}
                                               nameProp={"activo"}
                                               typeProp={"checkbox"} extraInputClass={"checkbox-activo"}
                                               onChangeFunc={(e) => {
                                                   vendedorTemp.activo = e.target.checked
                                               }} defaultChecked={vendedorTemp.activo}/>

                                <LabelTexto
                                    textoLabel="Contraseña"
                                    textoError=""
                                    nameProp="password"
                                    typeProp="password"
                                    extraLabelClass="label-plato vendedor-label"
                                    extraInputClass="input-plato input-vendedor"
                                    onChangeFunc={(e) => {
                                        vendedorTemp.password = e.target.value;
                                    }}
                                />
                                <LabelTexto
                                    textoLabel="Confirmar"
                                    textoError={vendedorTemp.errorPassword}
                                    nameProp="confirmPassword"
                                    typeProp="password"
                                    extraLabelClass="label-plato vendedor-label"
                                    extraInputClass="input-plato input-vendedor"
                                    onChangeFunc={(e) => {
                                        vendedorTemp.confirmPassword = e.target.value;
                                    }}
                                />
                            </div>
                        </div>
                    ))}
                </div>

                <button
                    type="button"
                    disabled={cargando}
                    className={`boton-crear boton-crear-submit ${cargando ? "boton-desactivado" : ""}`}
                    onClick={async () => {
                        setCargando(true);

                        let invalido = false;
                        const vendedoresValidados = vendedoresNuevos.map(v => {
                            const validado = validarVendedorNuevo(v);
                            if (validado.errorNombre || validado.errorPassword) invalido = true;
                            return validado;
                        });

                        if (invalido) {
                            setVendedoresNuevos(vendedoresValidados);
                            setCargando(false);
                            return;
                        }

                        const respuesta = await VendedorService.crear(vendedoresValidados);

                        if (respuesta.status === 409) {
                            const vendedoresConflicto = vendedoresValidados.map(v =>
                                v.nombre === respuesta.content?.nombre
                                    ? {...v, errorNombre: "Este nombre ya le pertenece a otro vendedor"}
                                    : v
                            );
                            setVendedoresNuevos(vendedoresConflicto);
                        } else if (respuesta.status === 201) {
                            setVendedoresNuevos([plantillaVendedorNuevo()]);
                            await recargarVendedores(numPagina - 1, estado);
                        }

                        setCargando(false);
                    }}
                >
                    {cargando ? "Espera..." : "Crear"}
                </button>
            </div>

            {/* ── Sección existentes ── */}
            <div className="seccion-existentes">
                <h3 className="gestion-subtitulo">Vendedores existentes</h3>
                <SelectEstado 
                    estado={estado}
                    textoError=""
                    onChangeFunc={(e) => setEstado(e.target.value)}
                />
                <div className="contenedor-categorias-viejas vendedores-grid vendedores-grid--existentes">
                    {vendedoresViejos.length === 0 ? (
                        <div className="vendedor-vacio">No se encontraron vendedores.</div>
                    ) : (
                        vendedoresViejos.map(vendedorViejo => (
                            <VendedorExistenteCard
                                key={vendedorViejo.id}
                                data={{
                                    vendedorViejo,
                                    vendedoresViejos,
                                    setVendedoresViejos,
                                    validarVendedorViejo,
                                    estado: vendedorViejo.estado
                                }}
                            />
                        ))
                    )}
                </div>
            </div>

            <PaginationNavBar pagination={vendedoresPaginacion} url={"/admin/vendedor?page="}/>
        </div>
    );
}