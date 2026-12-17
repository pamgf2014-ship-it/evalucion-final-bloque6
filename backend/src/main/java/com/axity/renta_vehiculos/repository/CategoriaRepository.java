package com.axity.renta_vehiculos.repository;

import com.axity.renta_vehiculos.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
