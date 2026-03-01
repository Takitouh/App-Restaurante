const PlatosService = {
    obtenerPlatos: async function (page, categoria) {
        try {
            if (categoria === ""){
                console.warn("No se indico una categoria en la lista de platos.")
                return 400
            }

            let url = `/api/v1/plato/get?page=${page}&size=5`
            url += categoria !== "" ? `&categoria=${categoria}` : ""
            const respuesta = await fetch(url, {
                method: "GET",
                headers: {'Content-Type': 'application/json'}
            });


            if (!respuesta.ok) {
                console.error("El servidor rechazó la solicitud. Status:", respuesta.status)
                return respuesta.status
            }

            return await respuesta.json()
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    crearPlatos: async function (platosNuevos) {
        const imgsPlatos = []
        const platos = platosNuevos.map(platoNuevo => {
            imgsPlatos.push(platoNuevo.img)
            return {
                nombre: platoNuevo.nombre,
                precio: platoNuevo.precio,
                descripcion: platoNuevo.descripcion,
                activo: platoNuevo.activo,
                idCategoria: platoNuevo.idCategoria
            }
        })
        try {
            const jsonPlatos = JSON.stringify(platos)
            const blobPlato = new Blob([jsonPlatos], {type: "application/json"})
            const formData = new FormData()
            formData.set("platos", blobPlato)

            imgsPlatos.forEach(img => {
                formData.append("imgs", img)
            })

            const respuesta = await fetch('/api/v1/plato/post', {
                method: "POST",
                body: formData
            });

            const respuestaJson = await respuesta.json()

            if (respuesta.status === 409) {
                console.warn("Conflicto con la peticion:", respuestaJson.status, respuestaJson.detail)
                return {
                    nombre: respuestaJson.detail.substring(36),
                    status: respuestaJson.status
                }
            }

            if (!respuesta.ok) {
                alert("No se pudo crear los platos.")
                console.error("El servidor rechazó la creacion. Status:", respuesta.status)
                return []
            }

            alert("Platos creados.")
            return respuestaJson
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    actualizarPlato: async function (id, plato, img) {
        try {
            const platoReq = {
                nombre: plato.nombre,
                precio: parseInt(plato.precio),
                descripcion: plato.descripcion,
                activo: plato.activo,
                idCategoria: plato.idCategoria
            }

            const jsonPlato = JSON.stringify(platoReq)
            const blobPlato = new Blob([jsonPlato], {type: "application/json"})
            const formData = new FormData()
            formData.set("plato", blobPlato)
            formData.set("img", img ? img : null)

            const respuesta = await fetch('/api/v1/plato/patch/' + id, {
                method: "PATCH",
                body: formData
            });
            if (respuesta.status === 409){
                const respuestaJson = await respuesta.json()
                console.warn("Conflicto con la peticion:", respuestaJson.status, respuestaJson.detail)
                return {
                    nombre: respuestaJson.detail.substring(36),
                    status: respuestaJson.status
                }
            }


            if (!respuesta.ok) {
                alert("No se pudo actualizar el plato.")
                console.error("El servidor rechazó la actualizacion. Status:", respuesta.status)
                return false
            }

            alert("Plato actualizado.")
            return true
        } catch (e) {
            alert("No se pudo actualizar el plato.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return false
        }
    },
    eliminarPlato: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/plato/delete/' + id, {
                method: "DELETE",
                headers: {'Content-Type': 'application/json'},
            });


            if (!respuesta.ok) {
                alert("No se pudo eliminar el plato.")
                console.error("El servidor rechazó la eliminación. Status:", respuesta.status)
                return false
            }

            alert("Plato eliminado.")
            return true
        } catch (e) {
            alert("No se pudo eliminar el plato.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return false
        }
    },
    obtenerNombresPlatosCoincidencia: async function (coincidenciaNomb){
        try {
            let url = `/api/v1/plato/busqueda-platos/${coincidenciaNomb}`
            const respuesta = await fetch(url, {
                method: "GET",
                headers: {'Content-Type': 'application/json'}
            });


            if (!respuesta.ok) {
                console.error("El servidor rechazó la solicitud. Status:", respuesta.status)
                return respuesta.status
            }

            return await respuesta.json()
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    obtenerPlatoPorNombre: async function (nombre){
        try {
            let url = `/api/v1/plato/get/${nombre}`
            const respuesta = await fetch(url, {
                method: "GET",
                headers: {'Content-Type': 'application/json'}
            });


            if (!respuesta.ok) {
                console.error("El servidor rechazó la solicitud. Status:", respuesta.status)
                return respuesta.status
            }

            return await respuesta.json()
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    validarCamposPlato: function (platoValidar) {
        let invalido = false
        const nombreVacio = platoValidar.nombre === undefined || platoValidar.nombre.trim() === ""
        const precioVacio = platoValidar.precio === undefined || platoValidar.precio <= 0
        const descripVacia = platoValidar.descripcion === undefined || platoValidar.descripcion.trim() === ""
        const errorCategoria = platoValidar.idCategoria === undefined || platoValidar.idCategoria === null
        const errorImagen = platoValidar.img === undefined || platoValidar.img === null

        if (nombreVacio || precioVacio || descripVacia || errorCategoria || errorImagen) {
            invalido = true
        }

        return [{
            ...platoValidar,
            errorNombre: nombreVacio ? "El nombre no puede estar vacío." : "",
            errorPrecio: precioVacio ? "Precio invalido." : "",
            errorDescripcion: descripVacia ? "La descripcion no puede estar vacia." : "",
            errorIdCategoria: errorCategoria ? "Seleccione una categoria." : "",
            errorImg: errorImagen ? "Seleccione una imagen." : ""
        }, invalido]
    }
}

export default PlatosService