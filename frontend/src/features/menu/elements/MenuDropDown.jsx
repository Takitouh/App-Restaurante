export default function MenuDropDown({menu, isActive}) {
    return (
        <nav className={"dropdown-menu " + isActive}>
            <ul>
                {menu.map(categoria => {
                    return (
                        <li key={categoria.nombre}>
                            <a className={"link-menu-categoria"} href={"#" + categoria.nombre}>
                                {categoria.nombre}
                            </a>
                        </li>
                    )
                })}
            </ul>
        </nav>
    )
}