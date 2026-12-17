package com.axity.renta_vehiculos.controller;

import com.axity.renta_vehiculos.dto.VehiculoRequest;
import com.axity.renta_vehiculos.entity.Categoria;
import com.axity.renta_vehiculos.entity.EstadoVehiculo;
import com.axity.renta_vehiculos.entity.Vehiculo;
import com.axity.renta_vehiculos.exception.BusinessException;
import com.axity.renta_vehiculos.repository.CategoriaRepository;
import com.axity.renta_vehiculos.repository.VehiculoRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VehiculoController {

    private final VehiculoRepository vehiculoRepository;
    private final CategoriaRepository categoriaRepository;

    public VehiculoController(VehiculoRepository vehiculoRepository,
                              CategoriaRepository categoriaRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @GetMapping("/vehiculos")
    public List<Vehiculo> listarVehiculos() {
        return vehiculoRepository.findAll();
    }

    @GetMapping("/vehiculos/disponibles")
    public List<Vehiculo> listarDisponibles() {
        return vehiculoRepository.findByEstado(EstadoVehiculo.DISPONIBLE);
    }

    @PostMapping("/vehiculos")
    public Vehiculo crear(@Valid @RequestBody VehiculoRequest req) {
        if (vehiculoRepository.existsByPlacas(req.placas())) {
            throw new BusinessException("Ya existe un vehículo con esas placas");
        }
        Categoria categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new BusinessException("Categoría no encontrada"));

        Vehiculo v = new Vehiculo();
        v.setMarca(req.marca());
        v.setModelo(req.modelo());
        v.setAnio(req.anio());
        v.setPlacas(req.placas());
        v.setColor(req.color());
        v.setEstado(EstadoVehiculo.DISPONIBLE);
        v.setCategoria(categoria);
        return vehiculoRepository.save(v);
    }

    @PatchMapping("/vehiculos/{id}/estado")
    public Vehiculo cambiarEstado(@PathVariable Long id, @RequestParam EstadoVehiculo estado) {
        Vehiculo v = vehiculoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Vehículo no encontrado"));
        v.setEstado(estado);
        return vehiculoRepository.save(v);
    }
}
