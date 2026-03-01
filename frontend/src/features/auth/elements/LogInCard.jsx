import AuthCard from "./AuthCard.jsx";
import {useState} from "react";
import AuthAPI from "../../../services/AuthAPI.js";
import {useNavigate} from "react-router-dom";

export default function LogInCard() {
    let usuario = ""
    let psw = ""
    const [errorMsj, setErrorMsj] = useState("")

    const navigate = useNavigate()

    async function manejarLogIn() {
        const respuesta = await AuthAPI.logIn(usuario, psw)

        if (respuesta.status === 401) {
            setErrorMsj("Usuario o contraseña invalidas.")
        }
        if (!respuesta.ok) {
            throw new Error("Error en la respuesta del servidor con el login.")
        }
        navigate("/admin-menu/categorias")

    }

    return (
        <AuthCard>
            <label>
                <span className={"error-msj"}>{errorMsj}</span>
                <h5>Usuario</h5>
                <input name={"usuario"} type={"text"} onChange={(e) => {
                    usuario = e.target.value
                }}/>
            </label>
            <label>
                <h5>Contraseña</h5>
                <input name={"password"} type={"password"} onChange={(e) => {
                    psw = e.target.value
                }}/>
            </label>
            <button type={"button"} className={"boton-stl-1"} onClick={manejarLogIn}>Entrar</button>
        </AuthCard>
    )
}

