package com.v1.restaurante.repository;

import com.v1.restaurante.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRepositoryRol extends JpaRepository<Rol, Long> {
    Rol findByRol(String rol);
}
