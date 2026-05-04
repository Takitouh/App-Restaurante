export default function SelectEstado({estado, onChangeFunc, textoError, ...rest}) {
    const estados = [
        {valor: "TODOS", etiqueta: "TODOS"},
        {valor: "ACTIVO", etiqueta: "ACTIVO"},
        {valor: "DESACTIVADO", etiqueta: "DESACTIVADO"},
        {valor: "ELIMINADO", etiqueta: "ELIMINADO"}
    ];

    return (
        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className="label-estado">
                Filtrar por estado
                <select 
                    className="select-estado" 
                    value={estado}
                    onChange={onChangeFunc}
                    {...rest}
                >
                    {estados.map(est => {
                        return (
                            <option
                                key={est.valor}
                                value={est.valor}
                            >
                                {est.etiqueta}
                            </option>
                        )
                    })}
                </select>
            </label>
        </div>
    )
}

