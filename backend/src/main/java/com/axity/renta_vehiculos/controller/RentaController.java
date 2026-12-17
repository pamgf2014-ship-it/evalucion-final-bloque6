package com.axity.renta_vehiculos.controller;

import com.axity.renta_vehiculos.dto.DevolucionRequest;
import com.axity.renta_vehiculos.dto.RentaRequest;
import com.axity.renta_vehiculos.entity.Renta;
import com.axity.renta_vehiculos.service.RentaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentas")
public class RentaController {

    private final RentaService rentaService;

    public RentaController(RentaService rentaService) {
        this.rentaService = rentaService;
    }

    @GetMapping
    public List<Renta> listarTodas() {
        return rentaService.listarTodas();
    }

    @GetMapping("/activas")
    public List<Renta> listarActivas() {
        return rentaService.listarActivas();
    }

    @PostMapping
    public Renta registrarRenta(@Valid @RequestBody RentaRequest request) {
        return rentaService.registrarRenta(request);
    }

    @PostMapping("/{id}/devolucion")
    public Renta registrarDevolucion(@PathVariable Long id, @Valid @RequestBody DevolucionRequest request) {
        return rentaService.registrarDevolucion(id, request);
    }
}