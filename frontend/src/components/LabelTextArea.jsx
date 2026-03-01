export default function LabelTextArea(
    {
        textoLabel, textoError, nameProp, extraLabelClass = "", extraInputClass = ""
        , onChangeFunc, ...rest
    }
) {
    return (
        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className={extraLabelClass}>
                {textoLabel}
                <textarea className={extraInputClass}
                          name={nameProp}
                          onChange={onChangeFunc}
                          {...rest}
                >
            </textarea>
            </label>
        </div>
    )
}