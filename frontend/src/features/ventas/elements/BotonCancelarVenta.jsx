export default function BotonCancelarVenta({ id, funcionCancelar }) {
    return (
        <button
            type="button"
            className="boton-cancelar-venta"
            aria-label="Cancelar venta"
            onClick={() => funcionCancelar(id)}
        >
            <svg xmlns="http://www.w3.org/2000/svg" width="1rem" height="1rem" viewBox="0 0 24 24" fill="none">
                <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
            </svg>
            Cancelar
        </button>
    );
}