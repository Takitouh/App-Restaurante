package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRepositoryPermiso extends JpaRepository<Permiso, Long> {
}
