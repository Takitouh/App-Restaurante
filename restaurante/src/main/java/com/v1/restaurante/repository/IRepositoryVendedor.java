package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Vendedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRepositoryVendedor extends JpaRepository<Vendedor, Long> {

    @Query(nativeQuery = true, value = "SELECT v.* FROM vendedor v INNER JOIN usuario u ON u.id = v.usuario_id")
    Page<Vendedor> obtenerTodos(Pageable pageable);

    @Query(nativeQuery = true, value = "SELECT v.* FROM vendedor v INNER JOIN usuario u ON u.id = v.usuario_id WHERE v.estado = :estado")
    Page<Vendedor> obtenerTodosFiltroEstado(Pageable pageable, String estado);

    @Query(nativeQuery = true,
    value = "SELECT v.* FROM vendedor v INNER JOIN usuario u ON u.id = v.usuario_id WHERE u.id = :idUser")
    Optional<Vendedor> findVendedorByIdUser(Long idUser);
}

