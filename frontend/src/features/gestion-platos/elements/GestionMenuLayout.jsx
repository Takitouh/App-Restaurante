import {useLocation, useNavigate} from "react-router-dom";

export default function GestionMenuLayout({children}) {
    const navigate = useNavigate()
    const location = useLocation()
    const tabActiva = location.pathname === "/admin/menu/categorias" ? "categorias"
        : location.pathname === "/admin/menu/platos" ? "platos"
            : location.pathname === "/admin/mesas" ? "mesas" : location.pathname === "/admin/vendedor" ? "vendedor" : ""

    return (
        <main className="gestion-menu-layout">
            <h1 className="gestion-titulo">Gestion de restaurante</h1>
            <nav className="gestion-nav">
                <button type={"button"}
                        className={`tab-button ${tabActiva === 'categorias' ? 'tabActivada' : ''}`}
                        onClick={() => {
                            navigate("/admin/menu/categorias")
                        }}
                >
                    Categorias
                </button>

                <button type={"button"}
                        className={`tab-button ${tabActiva === 'platos' ? 'tabActivada' : ''}`}
                        onClick={() => {
                            navigate("/admin/menu/platos")
                        }}
                >
                    Platos
                </button>

                <button type={"button"}
                        className={`tab-button ${tabActiva === 'mesas' ? 'tabActivada' : ''}`}
                        onClick={() => {
                            navigate("/admin/mesas")
                        }}
                >
                    Mesas
                </button>

                <button type={"button"}
                        className={`tab-button ${tabActiva === 'vendedor' ? 'tabActivada' : ''}`}
                        onClick={() => {
                            navigate("/admin/vendedor")
                        }}
                >
                    Vendedor
                </button>
            </nav>
            {children}
        </main>
    )
}