package com.axity.renta_vehiculos.repository;

import com.axity.renta_vehiculos.entity.EstadoVehiculo;
import com.axity.renta_vehiculos.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    List<Vehiculo> findByEstado(EstadoVehiculo estado);
    boolean existsByPlacas(String placas);
}
