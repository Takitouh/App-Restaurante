const CategoriaService = {
    obtenerCategorias: async function () {
        try {
            const respuesta = await fetch('/api/v1/categoria-plato/get', {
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
    crearCategorias: async function (categoriasNuevas) {
        const categorias = categoriasNuevas.map(categoriaNueva => {
            return {
                nombre: categoriaNueva.nombre,
                activo: categoriaNueva.activo
            }
        })

        console.log(categorias)

        try {
            const respuesta = await fetch('/api/v1/categoria-plato/post', {
                method: "POST",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(categorias)
            });

            const respuestaJson = await respuesta.json()


            if (respuesta.status === 409) {
                alert("No se pudo crear las categorias.")
                console.warn("Conflicto con la peticion:", respuestaJson.status, respuestaJson.detail)
                return []
            }

            if (!respuesta.ok) {
                alert("No se pudo crear las categorias.")
                console.error("El servidor rechazó la creacion. Status:", respuesta.status)
                return []
            }

            alert("Categorias creadas.")
            return respuestaJson
        } catch (e) {
            alert("No se pudo crear las categorias.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    },
    actualizarCategoria: async function (id, categoria) {
        try {
            const categoriaJson = {
                nombre: categoria.nombre,
                activo: categoria.activo
            }


            const respuesta = await fetch('/api/v1/categoria-plato/patch/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(categoriaJson)
            });

            if (respuesta.status === 409) {
                alert("No se pudo actualizar la categoria.")
                const respuestaJson = await respuesta.json()
                console.warn("Conflicto con la peticion:", respuestaJson.status, respuestaJson.detail)
                return respuestaJson
            }

            if (!respuesta.ok) {
                alert("No se pudo actualizar la categoria.")
                console.error("El servidor rechazó la actualizacion. Status:", respuesta.status)
                return 500
            }

            alert("Categoria actualizada.")
            return 200
        } catch (e) {
            alert("No se pudo actualizar la categoria.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return 500
        }
    }
    ,
    eliminarCategoria: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/categoria-plato/delete/' + id, {
                method: "DELETE",
                headers: {'Content-Type': 'application/json'},
            });

            if (!respuesta.ok) {
                alert("No se pudo eliminar la categoria.")
                console.error("El servidor rechazó la eliminación. Status:", respuesta.status)
                return false
            }

            alert("Categoria eliminada.")
            return true
        } catch (e) {
            alert("No se pudo eliminar la categoria.")
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return false
        }
    },
    validarNombreRepetidoCategoriasTemporales: function (categoriasTemporales) {
        const nombresCategoriasExistentes = new Set()
        let invalido = false

        const categoriasValidados = categoriasTemporales.map(categoriaExistente => {
            if (nombresCategoriasExistentes.has(categoriaExistente.nombre)) {
                categoriaExistente.errorNombre = "Este nombre ya pertenece a otra categoria de esta lista."
                invalido = true
            } else {
                nombresCategoriasExistentes.add(categoriaExistente.nombre)
            }
            return {...categoriaExistente}
        })

        return [categoriasValidados, invalido]
    },
    validarNombreRepetidoCategoriasExistentes: function (categoriasExistentes, categoriasTemporales) {
        const nombresCategoriasExistentes = new Set()
        let invalido = false

        categoriasExistentes.forEach(categoriaExistente => {
            nombresCategoriasExistentes.add(categoriaExistente.nombre)
        })

        const categoriasValidados = categoriasTemporales.map(categoriaTemp => {
            if (nombresCategoriasExistentes.has(categoriaTemp.nombre)) {
                categoriaTemp.errorNombre = "Este nombre ya pertenece a otra categoria existente."
                invalido = true
            }

            return {...categoriaTemp}
        })

        return [categoriasValidados, invalido]
    }
}

export default CategoriaService