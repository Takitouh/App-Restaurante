import AuthCard from "./AuthCard.jsx";
import {useState} from "react";
import AuthAPI from "../../../services/AuthAPI.js";
import {useNavigate} from "react-router-dom";

export default function LogInCard() {
    const [usuario, setUsuario] = useState("")
    const [psw, setPsw] = useState("")
    const [errorMsj, setErrorMsj] = useState("")

    const navigate = useNavigate()

    async function manejarLogIn() {
        const respuesta = await AuthAPI.logIn(usuario, psw)
        // Verificar si el usuario no está activo
        if (respuesta.status === 403 && respuesta.content.type === "USER_NOT_ENABLED") {
            setErrorMsj("El usuario no está activo actualmente.")
            return
        }

        if (respuesta.status === 401) {
            setErrorMsj("Usuario o contraseña invalidas.")
            return
        }

        const roles = respuesta.content.roles
        let ruta = null

        if (roles.includes("ROLE_ADMIN")) {
            ruta = "/admin/menu/categorias"
        } else if (roles.includes("ROLE_VENDEDOR")) {
            ruta = "/ventas"
        } else {
            alert("El usuario introducido carece de permisos para acceder al sistema.")
            return
        }

        navigate(ruta)

    }

    return (
        <AuthCard>
            <label className={"auth-card__field"}>
                <span className={"auth-card__error error-msj"}>{errorMsj}</span>
                <h5 className={"auth-card__label"}>Usuario</h5>
                <input
                    className={"auth-card__input"}
                    name={"usuario"}
                    type={"text"}
                    onChange={(e) => {
                        setUsuario(e.target.value)
                    }}
                />
            </label>
            <label className={"auth-card__field"}>
                <h5 className={"auth-card__label"}>Contraseña</h5>
                <input
                    className={"auth-card__input"}
                    name={"password"}
                    type={"password"}
                    onChange={(e) => {
                        setPsw(e.target.value)
                    }}
                />
            </label>
            <button
                type={"button"}
                className={"auth-card__button boton-stl-1"}
                onClick={manejarLogIn}
            >
                Entrar
            </button>
        </AuthCard>
    )
}
