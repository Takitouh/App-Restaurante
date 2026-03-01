import {useState} from "react";
import {useLocation, useNavigate} from "react-router-dom";

export default function GestionMenuLayout({children}) {
    const path = useLocation()
    const tabValorInicial = path.pathname === "/admin-menu/categorias" ? "categorias" : "platos"
    const [tabActiva, setTabActiva] = useState(tabValorInicial)
    const navigate = useNavigate()


    return (
        <main className="gestion-menu-layout">
            <h1 className="gestion-titulo">Gestion de menu</h1>
            <nav className="gestion-nav">
                <button type={"button"}
                    className={`tab-button ${tabActiva === 'categorias' ? 'tabActivada' : ''}`}
                    onClick={() => {
                        setTabActiva('categorias')
                        navigate("/admin-menu/categorias")
                    }}
                >
                    Categorias
                </button>

                <button type={"button"}
                    className={`tab-button ${tabActiva === 'platos' ? 'tabActivada' : ''}`}
                    onClick={() => {
                        setTabActiva('platos')
                        navigate("/admin-menu/platos")
                    }}
                >
                    Platos
                </button>
            </nav>
            {children}
        </main>
    )
}