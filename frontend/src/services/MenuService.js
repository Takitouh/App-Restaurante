const MenuService = {
    obtenerMenu: async function(){
        try {
            const respuesta = await fetch('/api/v1/menu/get', {
                method: "GET",
                headers: {'Content-Type': 'application/json'}
            });


            if (!respuesta.ok) {
                console.error("El servidor rechazó la solicitud. Status:", respuesta.status)
                return []
            }

            return await respuesta.json()
        } catch (e) {
            console.error("Error de conexión (Servidor caído o sin internet):", e)
            return []
        }
    }
}

export default MenuService