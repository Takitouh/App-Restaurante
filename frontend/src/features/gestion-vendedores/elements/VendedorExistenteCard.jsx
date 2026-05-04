import BotonEliminar from "../../../components/BotonEliminar.jsx";
import BotonActualizar from "../../../components/BotonActualizar.jsx";
import LabelTexto from "../../../components/LabelTexto.jsx";
import LabelCheckbox from "../../../components/LabelCheckbox.jsx";
import VendedorService from "../../../services/VendedorService.js";

export default function VendedorExistenteCard({ data }) {

    // Si el vendedor está eliminado solo permitir que se revierta su eliminacion
    if (data.estado === "ELIMINADO") {
        return (
            <div
                key={data.vendedorViejo.id}
                className="categoria-vieja-wrapper vendedor-card vendedor-card--eliminado"
            >
                <p className="vendedor-estado-eliminado">Eliminado</p>
                <div className="vendedor-eliminado-contenido">
                    <div className="vendedor-eliminado-nombre-wrapper">
                        <p className="vendedor-eliminado-nombre">
                            Nombre vendedor: {data.vendedorViejo.nombre}
                        </p>
                    </div>
                    <button
                        type="button"
                        className="boton-revertir"
                        onClick={async () => {
                            const respuesta = await VendedorService.revertirEliminacion(data.vendedorViejo.id);
                            if (respuesta.status === 204 || respuesta.status === 200) {
                                data.setVendedoresViejos(data.vendedoresViejos.filter(v => v.id !== data.vendedorViejo.id));
                            }
                        }}
                    >
                        Revertir
                    </button>
                </div>
            </div>
        );
    }

    // Para ACTIVO y DESACTIVADO, mostrar UI completa
    return (
        <div
            key={data.vendedorViejo.id}
            className="categoria-vieja-wrapper vendedor-card vendedor-card--existente"
        >
            <div className="boton-admin-wrapper">
                <BotonEliminar
                    id={data.vendedorViejo.id}
                    funcionEliminar={async () => {
                        if (!confirm("¿Está seguro de eliminar este vendedor?")) return;
                        const respuesta = await VendedorService.eliminar(data.vendedorViejo.id);
                        if (respuesta.status === 204 || respuesta.status === 200) {
                            data.setVendedoresViejos(data.vendedoresViejos.filter(v => v.id !== data.vendedorViejo.id));
                        }
                    }}
                />
                <BotonActualizar
                    id={data.vendedorViejo.id}
                    funcionActualizar={async () => {
                        if (!data.vendedorViejo.dirty) {
                            console.warn("Sin cambios para editar vendedor.");
                            return;
                        }

                        const validado = data.validarVendedorViejo(data.vendedorViejo);
                        const invalido = !!(validado.errorNombre || validado.errorPassword);
                        validado.dirty = false;

                        data.setVendedoresViejos(data.vendedoresViejos.map(v =>
                            v.id === data.vendedorViejo.id ? validado : v
                        ));

                        if (invalido) return;

                        const respuesta = await VendedorService.actualizar(data.vendedorViejo.id, validado);

                        if (respuesta.status === 409) {
                            data.setVendedoresViejos(data.vendedoresViejos.map(v =>
                                v.nombre === respuesta.content?.nombre
                                    ? {
                                        ...v,
                                        errorNombre: "Este nombre ya le pertenece a otro vendedor"
                                    }
                                    : v
                            ));
                        } else if (respuesta.status === 200) {
                            alert("Vendedor actualizado.");
                        }
                    }}
                />
            </div>

            <div className="fila-nombre-activo vendedor-fila">
                <LabelTexto
                    textoLabel="Nombre"
                    textoError={data.vendedorViejo.errorNombre}
                    nameProp="nombre"
                    typeProp="text"
                    extraLabelClass="label-plato vendedor-label"
                    extraInputClass="input-plato input-vendedor"
                    defaultValue={data.vendedorViejo.nombre}
                    onChangeFunc={(e) => {
                        data.vendedorViejo.nombre = e.target.value;
                        data.vendedorViejo.dirty = true;
                    }}
                />

                <LabelCheckbox
                    textoLabel={"Activo"}
                    extraLabelClass={"label-checkbox-wrapper vendedor-checkbox-wrapper"}
                    nameProp={"activo"}
                    typeProp={"checkbox"}
                    extraInputClass={"checkbox-activo"}
                    onChangeFunc={(e) => {
                        data.vendedorViejo.activo = e.target.checked
                        data.vendedorViejo.dirty = true
                    }}
                    defaultChecked={data.vendedorViejo.estado === "ACTIVO"}
                />

                <LabelTexto
                    textoLabel="Contraseña"
                    textoError=""
                    nameProp="password"
                    typeProp="password"
                    extraLabelClass="label-plato vendedor-label"
                    extraInputClass="input-plato input-vendedor"
                    defaultValue=""
                    onChangeFunc={(e) => {
                        data.vendedorViejo.password = e.target.value;
                        data.vendedorViejo.dirty = true;
                    }}
                />
                <LabelTexto
                    textoLabel="Confirmar"
                    textoError={data.vendedorViejo.errorPassword}
                    nameProp="confirmPassword"
                    typeProp="password"
                    extraLabelClass="label-plato vendedor-label"
                    extraInputClass="input-plato input-vendedor"
                    defaultValue=""
                    onChangeFunc={(e) => {
                        data.vendedorViejo.confirmPassword = e.target.value;
                        data.vendedorViejo.dirty = true;
                    }}
                />
            </div>
        </div>
    );
}

