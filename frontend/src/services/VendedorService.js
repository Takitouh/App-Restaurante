const VendedorService = {
    obtenerTodos: async function (page, estado) {
        try {
            const url = `/api/v1/vendedor/get?page=${page}&size=20&estado=${estado}`;

            const respuesta = await fetch(url, {
                method: "GET",
                headers: {
                    'Content-Type': 'application/json'
                },
            });

            const respuestaJson = await respuesta.json();

            if (!respuesta.ok) {
                console.error("Error en la obtencion de vendedores: " + JSON.stringify(respuestaJson));
                return {status: respuesta.status, content: respuestaJson};
            }

            return {status: respuesta.status, content: respuestaJson};
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e);
            return {status: 500, content: []};
        }
    },

    crear: async function (vendedoresNuevos) {
        const vendedores = vendedoresNuevos.map(vendedorNuevo => {
            const estado = vendedorNuevo.activo ? "ACTIVO" : "DESACTIVADO";

            return {
                nombre: vendedorNuevo.nombre,
                password: vendedorNuevo.password,
                confirmPassword: vendedorNuevo.confirmPassword,
                estado: estado
            };
        });

        try {
            const respuesta = await fetch('/api/v1/vendedor/post', {
                method: "POST",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(vendedores)
            });

            const respuestaJson = await respuesta.json();

            if (!respuesta.ok) {
                alert("No se pudo crear los vendedores.");
                console.error("El servidor rechazó la creacion. Status:", respuesta.status);
                return {status: respuesta.status, content: respuestaJson};
            }

            alert("Vendedores creados.");
            return {status: respuesta.status, content: respuestaJson};
        } catch (e) {
            alert("No se pudo crear los vendedores.");
            console.error("Error de conexión (Servidor caído o sin internet):", e);
            return {status: 500, content: []};
        }
    },

    actualizar: async function (id, vendedor) {
        try {
            const estado = vendedor.activo ? "ACTIVO" : "DESACTIVADO";

            const vendedorJson = {
                nombre: vendedor.nombre,
                password: vendedor.password,
                confirmPassword: vendedor.confirmPassword,
                estado: estado // borrado lógico: se puede activar/desactivar desde aquí
            };

            console.log(vendedorJson)

            const respuesta = await fetch('/api/v1/vendedor/patch/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(vendedorJson)
            });

            const respuestaText = await respuesta.text();

            if (!respuesta.ok) {
                alert("No se pudo actualizar el vendedor.");
                console.error("El servidor rechazó la actualizacion: " + respuestaText);
                return {status: respuesta.status, content: respuestaText};
            }

            return {status: respuesta.status, content: respuestaText};
        } catch (e) {
            alert("No se pudo actualizar el vendedor.");
            console.error("Error de conexión (Servidor caído o sin internet):", e);
            return {status: 500, content: ""};
        }
    },

    eliminar: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/vendedor/delete/' + id, {
                method: "DELETE",
                headers: {'Content-Type': 'application/json'},
            });

            const respuestaText = await respuesta.text();

            if (!respuesta.ok) {
                alert("No se pudo eliminar el vendedor.");
                console.error("El servidor rechazó la eliminación: " + respuestaText);
                return {status: respuesta.status, content: respuestaText};
            }

            alert("Vendedor eliminado.");
            return {status: respuesta.status, content: respuestaText};
        } catch (e) {
            alert("No se pudo eliminar el vendedor.");
            console.error("Error de conexión (Servidor caído o sin internet):", e);
            return {status: 500, content: ""};
        }
    },
    revertirEliminacion: async function (id) {
        try {
            const respuesta = await fetch('/api/v1/vendedor/revertir-eliminacion/' + id, {
                method: "PATCH",
                headers: {'Content-Type': 'application/json'},
            });

            const respuestaText = await respuesta.text();

            if (!respuesta.ok) {
                alert("No se pudo revertir la eliminacion del vendedor.");
                console.error("El servidor rechazó la solicitud para revertir la eliminacion: " + respuestaText);
                return {status: respuesta.status, content: respuestaText};
            }

            alert("Vendedor re-activado.");
            return {status: respuesta.status, content: respuestaText};
        } catch (e) {
            alert("No se pudo revertir la eliminacion del vendedor.");
            console.error("Error de conexión (Servidor caído o sin internet):", e);
            return {status: 500, content: ""};
        }
    }
};

export default VendedorService;