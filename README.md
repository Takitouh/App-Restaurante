# 🍽️ APP - RESTAURANTE (v1.0)
Esta app, en su versión 1.0, ofrece a cualquier restaurante:

- Página de bienvenida
- Menú
- Administración del menú

**Versión:** 1.0

---

En este link podras ver un video de la demostracion de la version 1.0.0 de esta app:
https://www.youtube.com/watch?v=Ad7fkP79UCs

## 🎯 Propósito

Esta app puede ser modificada por cualquier restaurante para poder personalizar su propio menú y así contar con un menú digital al que puede ser accedido a través de un QR.

---

## 🛠️ Tecnologías usadas

- Spring Boot
- Spring Security
- JJWT
- React
- Vite

---

## 🚀 Futuras funcionalidades

Se planea añadir más funcionalidades a medida que las versiones avancen, como:

- Mostrar promociones sobre ciertos platos.
- Mostrar un video promocional.
- Añadir funcionalidades para vendedores.

---

## ⚙️ Instalación

Clona el repositorio en tu máquina local:

```bash
git clone https://github.com/Takitouh/App-Restaurante
```

---

## 💻 Uso

**Local**

1. Definir variables de entorno de `application.properties`.
2. Asegurarse de tener el servicio de MariaDB encendido.
3. Ir a la carpeta `frontend/` y ejecutar para encender el servidor de Vite.
4. Ejecutar la aplicación de Spring Boot.
5. La página debería ser servida en: *http://localhost:5173/*

```bash
npm run dev
```

---

## 📦 Despliegue (Docker)

1. Generar imagen manualmente o con el comando:

```bash
mvn spring-boot:build-image
```

2. Subir imagen a Docker Hub:

```bash
docker push [usuario/repositorio_dockerhub:[TAG]]
```

3. Crear VPS donde se alojará la aplicación.
4. Acceder al VPS mediante SSH.
5. Instalar Docker Engine.
6. Descargar la imagen de Docker Hub en el VPS:

```bash
docker pull [usuario/repositorio_dockerhub:[TAG]]
```

7. Crear `docker-compose.yml` junto a un archivo `.env` definiendo las variables de entorno. Ejemplo:

```yaml
services:
  db-restaurante:
    image: mariadb:10.11
    container_name: mariadb_server
    healthcheck:
      test: [ "CMD", "healthcheck.sh", "--connect", "--innodb_initialized" ]
      interval: 5s
      timeout: 5s
      retries: 5
    environment:
      MARIADB_ROOT_PASSWORD: ${ROOT_PSW_DB:?Error root psw no definida}
      MARIADB_DATABASE: ${NAME_DB:-restaurante}
      MARIADB_USER: ${USER_DB:-user}
      MARIADB_PASSWORD: ${PSW_DB:?Error psw DB no definida}
    ports:
      - "3306:3306"
    volumes:
      - db_data:/var/lib/mysql

  app-restaurante:
    image: takitouh/v1-restaurante:1.0.0
    container_name: restaurante-app-v1
    ports:
      - "8080:8080"
    restart: on-failure
    environment:
      SERVER_PORT: 8080
      SPRING_DATASOURCE_URL: ${URL_DB:?Error URL DB no definida}
      SPRING_DATASOURCE_USERNAME: ${USER_DB:-user}
      SPRING_DATASOURCE_PASSWORD: ${PSW_DB:?Error psw DB no definida}
      SPRING_DATASOURCE_DRIVER_CLASS_NAME: org.mariadb.jdbc.Driver
      SPRING_JPA_HIBERNATE_DDL_AUTO: update
      RUTA_IMAGENES: "/tmp/app-restaurante/imagenes-platos"
      SECURITY_JWT_PRIVATE_KEY: ${JWT_SECRET:?Error es necesario la llave privada JWT}
      SECURITY_JWT_USER_GENERATOR: ${JWT_SUBJECT:?Error es necesario el issuer}
      ADMIN_PSW: ${ADMIN_PSW:?Error es necesario definir la psw del administrador}
    volumes:
      - "./imagenes-platos:/tmp/app-restaurante/imagenes-platos"
    depends_on:
      db-restaurante:
        condition: service_healthy

volumes:
  db_data:
```

8. Ejecutar para levantar los servicios:

```bash
docker compose up -d
```

---

## ✉️ Contacto

Si quieres contribuir a este proyecto con alguna idea o si tienes preguntas sobre este proyecto, contáctame en:  
📧 salcedojaimesjhonjairo@gmail.com
