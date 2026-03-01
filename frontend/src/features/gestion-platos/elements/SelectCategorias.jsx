export default function SelectCategorias({categorias, textoError, plato, ...rest}) {
    return (
        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className="label-plato label-categoria">
                Filtrar por categoria
                <select className="select-categoria" {...rest} defaultValue={""}>
                    <option value={""} disabled={true} hidden={true}>Seleccione una categoria</option>
                    {categorias.map(categoria => {
                        return (
                            <option
                                key={categoria.id}
                                value={categoria.id}
                            >
                                {categoria.nombre}
                            </option>
                        )
                    })}
                </select>
            </label>
        </div>
    )
}