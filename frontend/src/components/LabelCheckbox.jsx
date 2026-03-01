export default function LabelCheckbox(
    {textoLabel, nameProp, typeProp, extraLabelClass = "", extraInputClass = ""
    , onChangeFunc, ...rest}
) {
    return (
        <label className={extraLabelClass}>
            {textoLabel}
            <input className={extraInputClass} name={nameProp}
                   type={typeProp} onChange={onChangeFunc} {...rest}/>
        </label>
    )
}