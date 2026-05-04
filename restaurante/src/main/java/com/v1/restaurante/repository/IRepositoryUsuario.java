package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface IRepositoryUsuario extends JpaRepository<Usuario, Long> {
    @Query(nativeQuery = true, value = "SELECT u.* FROM usuario u WHERE u.nombre = :nombreUsuario")
    Optional<Usuario> obtenerPorNombre(String nombreUsuario);

}
