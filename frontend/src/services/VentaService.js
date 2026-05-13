const VentaService = {
    obtenerPendientes: async function (estado = null) {
        try {
            let url = '/api/v1/venta/get-ventas-pendientes'

            if (estado) {
                url += '?estado=' + encodeURIComponent(estado)
            }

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
    obtenerPendiente: async function (id) {
        try {
            let url = `/api/v1/venta/get-venta-pendiente/${id}`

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

    // obtenerVentaCompleta: async function (id) {
    //     try {
    //         const respuesta = await fetch('/api/v1/venta/get-venta-completa/' + id, {
    //             method: "GET",
    //             headers: {
    //                 'Content-Type': 'application/json'
    //             },
    //         })
    //
    //         if (!respuesta.ok) {
    //             console.error("No se encontró la venta. Status:", respuesta.status)
    //             return null
    //         }
    //
    //         return await respuesta.json()
    //     } catch (e) {
    //         console.error("Error de conexión (Servidor caído o sin internet):", e)
    //         return null
    //     }
    // },

    crearOrdenVenta: async function (ventaDTO) {
        try {
            const ventaJson = JSON.stringify({
                numMesa: ventaDTO.numMesa,
                propina: ventaDTO.propina,
                detallesVenta: ventaDTO.detallesVenta
            })

            const respuesta = await fetch('/api/v1/venta/post', {
                method: "POST",
                headers: {'Content-Type': 'application/json'},
                body: ventaJson
            });

            const respuestaText = await respuesta.text()

            if (!respuesta.ok) {
                alert("No se pudo crear la orden de venta.")
                console.error("El servidor rechazó la creacion. Status:", respuesta.status)
                return {status: respuesta.status, content: respuestaText}
            }

            alert("Orden de venta creada exitosamente.")
            return {status: respuesta.status, content: respuestaText}
        } catch (e) {
            alert("No se pudo crear la orden de venta.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return {status: 500, content: ""}
        }
    },

    confirmarOrdenVenta: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/venta/confirmar/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
            });

            const respuestaJson = await respuesta.text()

            if (!respuesta.ok) {
                alert("No se pudo confirmar la orden de venta.")
                console.error("El servidor rechazó la confirmacion. Status:", respuesta.status)
                return null
            }

            alert("Venta confirmada exitosamente.")
            return respuestaJson
        } catch (e) {
            alert("No se pudo confirmar la orden de venta.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return null
        }
    },

    actualizar: async function (id, ventaDTO) {
        try {
            const ventaJson = JSON.stringify({
                numMesa: ventaDTO.numMesa,
                propina: ventaDTO.propina,
                detallesVenta: ventaDTO.detallesVenta
            })

            const respuesta = await fetch('/api/v1/venta/patch/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
                body: ventaJson
            });

            const respuestaText = await respuesta.text()

            if (!respuesta.ok) {
                alert("No se pudo actualizar la venta.")
                console.error("El servidor rechazó la actualizacion. Status:", respuesta.status)
                return {status: respuesta.status, content: respuestaText}
            }

            alert("Venta actualizada exitosamente.")
            return {status: respuesta.status, content: respuestaText}
        } catch (e) {
            alert("No se pudo actualizar la venta.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return {status: 500, content: ""}
        }
    },

    eliminar: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/venta/delete/' + id, {
                method: "DELETE",
                headers: {'Content-Type': 'application/json'},
            });

            if (!respuesta.ok) {
                alert("No se pudo eliminar la venta.")
                console.error("El servidor rechazó la eliminación. Status:", respuesta.status)
                return false
            }

            alert("Venta eliminada.")
            return true
        } catch (e) {
            alert("No se pudo eliminar la venta.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return false
        }
    },

    dividirOrden: async function (idVentaOriginal, nuevaOrdenDTO) {
        try {
            const ventaJson = JSON.stringify({
                numMesa: nuevaOrdenDTO.numMesa,
                propina: nuevaOrdenDTO.propina,
                detallesVenta: nuevaOrdenDTO.detallesVenta
            })

            const respuesta = await fetch(`/api/v1/venta/dividir/${idVentaOriginal}`, {
                method: "POST",
                headers: {'Content-Type': 'application/json'},
                body: ventaJson
            })

            if (!respuesta.ok) {
                const respuestaText = await respuesta.text()
                console.error("El servidor rechazo la division. Status:", respuesta.status)
                return {status: respuesta.status, content: respuestaText}
            }

            const respuestaJson = await respuesta.json()
            return {status: respuesta.status, data: respuestaJson}
        } catch (e) {
            console.error("Error de conexion (Servidor caido o sin internet):", e)
            return {status: 500, content: ""}
        }
    },
}

export default VentaService
