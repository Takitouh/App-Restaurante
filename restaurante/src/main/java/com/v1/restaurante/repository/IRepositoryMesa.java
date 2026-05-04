package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Mesa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface IRepositoryMesa extends JpaRepository<Mesa, Long> {
    Optional<Mesa> findMesaByNumMesa(String numMesa);

    @Query(value = "SELECT * FROM mesa m ORDER BY m.id",
    nativeQuery = true)
    Page<Mesa> obtenerTodasMesas(Pageable pageable);

    List<Mesa> findMesaByActivoTrue();

    int countByNumMesa(String numMesa);

}

