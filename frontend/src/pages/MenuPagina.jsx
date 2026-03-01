import HeaderMenu from "../features/menu/section/HeaderMenu.jsx";
import Menu from "../features/menu/section/Menu.jsx";
import {useMenu} from "../features/menu/hooks/useMenu.js";

export default function MenuPagina() {
    const {menu, cargandoMenu} = useMenu()

    if (cargandoMenu) {
        return (
            <h3>
                Cargando la pagina...
            </h3>
        )
    }

    return (
        <>
            <HeaderMenu menu={menu}/>
            <Menu menu={menu}/>
        </>
    )
}