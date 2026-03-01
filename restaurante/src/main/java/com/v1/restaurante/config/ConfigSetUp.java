package com.v1.restaurante.config;

import com.v1.restaurante.entity.Permiso;
import com.v1.restaurante.entity.Rol;
import com.v1.restaurante.entity.Usuario;
import com.v1.restaurante.repository.IRepositoryRol;
import com.v1.restaurante.repository.IRepositoryUsuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;

@Configuration @Slf4j
public class ConfigSetUp implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final IRepositoryRol repositorioRol;
    private final IRepositoryUsuario repositorioUsuario;

    @Value("${ruta.imagenes}")
    private String rutaCarpetaImagenes;
    @Value("${admin.psw}")
    private String pswAdmin;

    public ConfigSetUp(PasswordEncoder passwordEncoder, IRepositoryRol repositorioRol, IRepositoryUsuario repositorioUsuario) {
        this.passwordEncoder = passwordEncoder;
        this.repositorioRol = repositorioRol;
        this.repositorioUsuario = repositorioUsuario;
    }

    void inicializarDirectorioImagenes() throws IOException {
        Path path = Paths.get(rutaCarpetaImagenes).toAbsolutePath().normalize();

        log.info("Path para almacenar imagenes: {}", path);

        try {
            if (!Files.exists(path)) {
                log.info("Creando carpeta de imagenes.");
                Files.createDirectories(path);
                log.info("Creada carpeta de imagenes.");
            }

            if (!Files.isWritable(path)) {
                log.error("NO SE PUEDE ESCRIBIR EN LA CARPETA PARA ALMACENAR IMAGENES.");
                System.exit(1);
            }
        } catch (FileAlreadyExistsException e){
            log.warn("La carpeta para guardar imagenes ya existe.");
        }
    }

    void inicializarUsuarios() {
        if (repositorioRol.count() == 0) {
            Set<Permiso> permisos = new HashSet<>();
            Permiso permiso = new Permiso(null, "ADMINISTRAR_MENU", null);
            permisos.add(permiso);

            Set<Rol> roles = new HashSet<>();
            Rol rol = new Rol(null, "ADMIN", null, permisos);
            roles.add(rol);

            permiso.setRoles(roles);


            repositorioRol.saveAll(roles);

            String encodedPsw = passwordEncoder.encode(pswAdmin);
            Usuario usuario = new Usuario(null, "admin", encodedPsw, true, false, false, false, null, null, roles);

            repositorioUsuario.save(usuario);
        }
    }

    @Override
    public void run(String... args) throws Exception {
        this.inicializarDirectorioImagenes();
        this.inicializarUsuarios();
    }
}
