export default function BotonNuevaVenta({ onClick }) {
    return (
        <button
            type="button"
            className="boton-nueva-venta"
            aria-label="Nueva venta"
            onClick={onClick}
        >
            <svg xmlns="http://www.w3.org/2000/svg" width="1.2rem" height="1.2rem" viewBox="0 0 24 24" fill="none">
                <path d="M12 5V19M5 12H19" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
            </svg>
            Nueva Venta
        </button>
    );
}