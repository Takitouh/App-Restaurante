package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface IRepositoryCategoria extends JpaRepository<Categoria, Long> {

    @Query(nativeQuery = true, value = "SELECT * FROM categoria c WHERE c.nombre_categoria = :nombre")
    Optional<Categoria> buscarPorNombre(@Param(value = "nombre") String nombre);

    int countByNombre(String nombre);
}
