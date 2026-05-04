export default function BotonConfirmarVenta({ id, funcionConfirmar }) {
    return (
        <button
            type="button"
            className="boton-confirmar-venta"
            aria-label="Confirmar venta"
            onClick={() => funcionConfirmar(id)}
        >
            <svg xmlns="http://www.w3.org/2000/svg" width="1.1rem" height="1.1rem" viewBox="0 0 24 24" fill="none">
                <path d="M4 12.6111L8.92308 17.5L20 6.5" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
            </svg>
            Confirmar
        </button>
    );
}