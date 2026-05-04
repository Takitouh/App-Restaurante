package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Plato;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
@Repository
public interface IRepositoryPlato extends JpaRepository<Plato, Long> {
    @Query(value = "SELECT p FROM Plato p JOIN p.categoria c WHERE c.id = :idCat")
    Page<Plato> obtenerPlatosPorNombreCategoria(@Param(value = "idCat") Long idCat, Pageable pageable);

    @Query(nativeQuery = true, value = "SELECT * FROM plato p ORDER BY p.categoria_id")
    Page<Plato> obtenerTodosPlatos(Pageable pageable);

    int countByNombre(String nombre);

    Plato findByNombre(String nombre);

    @Query(nativeQuery = true, value = "SELECT p.nombre FROM plato p WHERE p.nombre LIKE(CONCAT(:nombreCoincidente, '%')) LIMIT 5")
    List<String> obtenerCoincidenciaNombres(@Param(value = "nombreCoincidente") String coincidencia);
}
