export default function LabelTexto({
                                       textoLabel, textoError, nameProp, typeProp, extraLabelClass = "", extraInputClass = ""
                                       , onChangeFunc, ...rest
                                   }) {
    return (

        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className={extraLabelClass}>
                {textoLabel}
                <input className={extraInputClass}
                       name={nameProp}
                       type={typeProp}
                       onChange={onChangeFunc}
                       {...rest} />
            </label>
        </div>
    )
}