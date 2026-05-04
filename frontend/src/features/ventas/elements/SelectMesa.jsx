export default function SelectMesa({ mesas, textoError, value, ...rest }) {
    return (
        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className="label-plato label-categoria">
                Seleccionar Mesa
                <select
                    className="select-categoria"
                    value={value || ""}
                    {...rest}
                >
                    <option value={""} disabled={true} hidden={true}>Seleccione una mesa</option>
                    {mesas.map(mesa => {
                        return (
                            <option
                                key={mesa.id}
                                value={mesa.numMesa}
                            >
                                Mesa {mesa.numMesa}
                            </option>
                        )
                    })}
                </select>
            </label>
        </div>
    )
}