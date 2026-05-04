1. [RESUELTO]: En la pagina login cuando se intenta logear con un vendedor que tiene su usuario desactivado no muestra
   ningun mensaje informativo al respecto
   *Detalles*

- En funcion manejarLogin() en LogInCard.jsx se obtiene el fetch del endpoint, el contenido que recibe puede usarse para
  mostrar este mensaje informativo, el objeto recibido en el fetch es: ({
  "detail": "El usuario enviado al login no esta activo, no es posible completar la autenticacion.",
  "instance": "/api/v1/auth/log-in",
  "status": 400, (Hay que cambiar este 400 por el codigo apropiado, esto se maneja en el GlobalHandlerExceptions)
  "title": "Error en la autenticacion del usuario.",
  "timestamp": "2026-04-13T00:16:01.010289400Z"
  })


2. [RESUELTO]: La tarjeta de vendedores existentes que estan ELIMINADOS necesitan una UI que permita revertir la eliminacion
 - La logica impide que se actualice a un vendedor en estado ELIMINADO lo que es correcto pero hace falta agregar un 
   elemento a la UI para revertir la eliminacion


3. [RESUELTO]: En la funcionalidad vendedor en el frontend se valida que contraseña y confirmacion contraseña sean iguales pero en el backend no