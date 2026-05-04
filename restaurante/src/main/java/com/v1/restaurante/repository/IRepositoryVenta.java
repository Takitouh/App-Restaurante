package com.v1.restaurante.repository;

import com.v1.restaurante.entity.DetalleVenta;
import com.v1.restaurante.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IRepositoryVenta extends JpaRepository<Venta, Long> {
    @Query(value = "SELECT dv.* FROM venta v INNER JOIN detalle_venta dv ON v.id = dv.venta_id WHERE v.id = :idVenta",
    nativeQuery = true)
    List<DetalleVenta> findAllDetalleVentaById(Long idVenta);
}

