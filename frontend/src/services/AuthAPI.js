const AuthAPI = {
    logIn: async function (usuario, psw) {
        try {
            const respuesta = await fetch('api/v1/auth/log-in', {
                method: "POST",
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    nombreUsuario: usuario,
                    psw: psw
                })
            })

            const respuestaJson = await respuesta.json()

            return {status: respuesta.status, content: respuestaJson}
        } catch (e) {
            throw new Error("Error en la conexion con el servidor.")
        }
    }
}

export default AuthAPI