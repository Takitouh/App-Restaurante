package com.v1.restaurante.repository;

import com.v1.restaurante.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRepositoryDetalleVenta extends JpaRepository<DetalleVenta, Long> {
}

