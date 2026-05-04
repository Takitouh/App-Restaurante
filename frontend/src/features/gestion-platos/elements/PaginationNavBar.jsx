import {Link} from "react-router-dom";

export default function PaginationNavBar({pagination, url}) {
    if (pagination === null) {
        return (<></>)
    }

    const numPaginas = pagination.page ? pagination.page.totalPages : 0
    const arrayNumPaginas = []
    for (let i = 1; i < numPaginas + 1; i++) {
        arrayNumPaginas.push(i)
    }


    return (
        <nav>
            <div className={"nav-pag"}>
                {arrayNumPaginas.map(numPag => {
                    return (
                        <Link className={"pag-link"} key={numPag} to={url + numPag}>{numPag}</Link>
                    )
                })}
            </div>
        </nav>
    )
}