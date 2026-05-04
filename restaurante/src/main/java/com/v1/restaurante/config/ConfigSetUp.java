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
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

@Configuration
@Slf4j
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
        } catch (FileAlreadyExistsException e) {
            log.warn("La carpeta para guardar imagenes ya existe.");
        }
    }

    void inicializarUsuarios() {
        if (repositorioRol.count() == 0) {
            Permiso permisoAdmin = new Permiso(null, "ADMINISTRAR", null);
            Permiso permisoVendedor = new Permiso(null, "VENTA", null);

            Set<Permiso> permisosAdmin = Set.of(permisoAdmin);
            Set<Permiso> permisosVendedor = Set.of(permisoVendedor);

            Rol rolAdmin = new Rol(null, "ADMIN", null, permisosAdmin);
            Rol rolVendedor = new Rol(null, "VENDEDOR", null, permisosVendedor);

            Set<Rol> rolesAdmin = Set.of(rolAdmin);
            Set<Rol> rolesVendedor = Set.of(rolVendedor);

            permisoAdmin.setRoles(rolesAdmin);
            permisoVendedor.setRoles(rolesVendedor);

            repositorioRol.saveAll(rolesAdmin);
            repositorioRol.saveAll(rolesVendedor);

            String encodedPswAdmin = passwordEncoder.encode(pswAdmin);
            Usuario admin = new Usuario(null, "admin", encodedPswAdmin, true, true, true, true, null, null, rolesAdmin);
            repositorioUsuario.save(admin);
        }
    }

    @Override
    public void run(String... args) throws Exception {
        this.inicializarDirectorioImagenes();
        this.inicializarUsuarios();
    }
}

