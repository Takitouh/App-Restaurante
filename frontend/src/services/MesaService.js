const MesaService = {
    obtenerTodos: async function (page = 0) {
        try {
            const url = `/api/v1/mesa/get?page=${page}&size=10`
            const respuesta = await fetch(url, {
                method: "GET",
                headers: {
                    'Content-Type': 'application/json'
                },
            })

            if (!respuesta.ok) {
                return respuesta.status
            }

            return await respuesta.json()
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    obtenerActivas: async function () {
        try {
            const url = '/api/v1/mesa/get-activas'
            const respuesta = await fetch(url, {
                method: "GET",
                headers: {
                    'Content-Type': 'application/json'
                },
            })

            if (!respuesta.ok) {
                const text = await respuesta.text()
                return {
                    status: respuesta.status,
                    content: text
                }
            }
            const json = await respuesta.json()

            return {
                status: respuesta.status,
                content: json
            }
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return {
                status: 500,
                content: []
            }
        }
    },
    crear: async function (mesasNuevas) {
        const mesas = mesasNuevas.map(mesaNueva => {
            return {
                numMesa: mesaNueva.numMesa,
                activo: mesaNueva.activo
            }
        })

        console.log(mesas)

        try {
            const respuesta = await fetch('/api/v1/mesa/post', {
                method: "POST",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(mesas)
            });

            const respuestaJson = await respuesta.json()

            if (respuesta.status === 409) {
                console.warn("Conflicto con la peticion:", respuestaJson.status, respuestaJson.detail)
                return {
                    numMesa: respuestaJson.detail.substring(33),
                    status: respuestaJson.status
                }
            }

            if (!respuesta.ok) {
                alert("No se pudo crear las mesas.")
                console.error("El servidor rechazó la creacion. Status:", respuesta.status)
                return []
            }

            alert("Mesas creadas.")
            return respuestaJson
        } catch (e) {
            alert("No se pudo crear las mesas.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },

    actualizar: async function (id, mesa) {
        try {
            const mesaJson = {
                numMesa: mesa.numMesa,
                activo: mesa.activo
            }

            const respuesta = await fetch('/api/v1/mesa/patch/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(mesaJson)
            });


            if (respuesta.status === 409) {
                const json = await respuesta.json()
                console.warn("Conflicto con la peticion:", json.status, json.detail)
                return {
                    numMesa: json.detail.substring(33),
                    status: json.status
                }
            }

            if (!respuesta.ok) {
                const text = await respuesta.text()
                console.error("El servidor rechazó la actualizacion. Status:", respuesta.status)
                return {status: respuesta.status, content: text}
            }

            alert("Mesa actualizada.")
            return {status: respuesta.status, content: respuesta}
        } catch (e) {
            alert("No se pudo actualizar la mesa.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return {status: 500, content: []}
        }
    },

    eliminar: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/mesa/delete/' + id, {
                method: "DELETE",
                headers: {'Content-Type': 'application/json'},
            });

            if (!respuesta.ok) {
                alert("No se pudo eliminar la mesa.")
                console.error("El servidor rechazó la eliminación. Status:", respuesta.status)
                return false
            }

            alert("Mesa eliminada.")
            return true
        } catch (e) {
            alert("No se pudo eliminar la mesa.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return false
        }
    }
}

export default MesaService

