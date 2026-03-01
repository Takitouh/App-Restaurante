export default function LabelImagen({textoError, plato}) {
    return (
        <div className={"inp-wrapper"}>
            <span className={"error-msj"}>{textoError}</span>
            <label className="label-plato label-imagen">
                Imagen
                <input
                    className="input-imagen"
                    type="file"
                    onChange={(e) => {
                        plato.img = e.target.files[0]
                        plato.dirty = true
                    }}
                />
            </label>
        </div>
    )
}