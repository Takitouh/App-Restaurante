import {Link} from "react-router-dom";

export default function PaginationNavBar({platosPagination}) {
    if (platosPagination === null) {
        return (<></>)
    }

    const numPaginas = platosPagination.page ? platosPagination.page.totalPages : 0
    const arrayNumPaginas = []
    for (let i = 1; i < numPaginas + 1; i++) {
        arrayNumPaginas.push(i)
    }


    return (
        <nav>
            <div className={"nav-pag"}>
                {arrayNumPaginas.map(numPag => {
                    return (
                        <Link className={"pag-link"} key={numPag} to={"/admin-menu/platos?page=" + numPag}>{numPag}</Link>
                    )
                })}
            </div>
        </nav>
    )
}