    package com.axity.renta_vehiculos.service;

import com.axity.renta_vehiculos.dto.DevolucionRequest;
import com.axity.renta_vehiculos.dto.RentaRequest;
import com.axity.renta_vehiculos.entity.*;
import com.axity.renta_vehiculos.exception.BusinessException;
import com.axity.renta_vehiculos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentaService {

    private final RentaRepository rentaRepository;
    private final ClienteRepository clienteRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EmpleadoRepository empleadoRepository;

    public RentaService(RentaRepository rentaRepository,
                        ClienteRepository clienteRepository,
                        VehiculoRepository vehiculoRepository,
                        EmpleadoRepository empleadoRepository) {
        this.rentaRepository = rentaRepository;
        this.clienteRepository = clienteRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.empleadoRepository = empleadoRepository;
    }

    public List<Renta> listarTodas() {
        return rentaRepository.findAll();
    }

    public List<Renta> listarActivas() {
        return rentaRepository.findByEstado(EstadoRenta.ACTIVA);
    }

    @Transactional
    public Renta registrarRenta(RentaRequest req) {
        if (req.fechaFin().isBefore(req.fechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser menor a la fecha de inicio");
        }

        Cliente cliente = clienteRepository.findById(req.clienteId())
                .orElseThrow(() -> new BusinessException("Cliente no encontrado"));

        Vehiculo vehiculo = vehiculoRepository.findById(req.vehiculoId())
                .orElseThrow(() -> new BusinessException("Vehículo no encontrado"));

        Empleado empleado = empleadoRepository.findById(req.empleadoId())
                .orElseThrow(() -> new BusinessException("Empleado no encontrado"));

        if (vehiculo.getEstado() != EstadoVehiculo.DISPONIBLE) {
            throw new BusinessException("El vehículo no está disponible (rentado o con falla mecánica)");
        }

        long dias = ChronoUnit.DAYS.between(req.fechaInicio(), req.fechaFin()) + 1;
        BigDecimal tarifa = vehiculo.getCategoria().getTarifaDiaria();
        BigDecimal montoTotal = tarifa.multiply(BigDecimal.valueOf(dias));

        Renta renta = new Renta();
        renta.setCliente(cliente);
        renta.setVehiculo(vehiculo);
        renta.setEmpleado(empleado);
        renta.setFechaInicio(req.fechaInicio());
        renta.setFechaFin(req.fechaFin());
        renta.setTarifaAplicada(tarifa);
        renta.setMontoTotal(montoTotal);
        renta.setEstado(EstadoRenta.ACTIVA);

        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        vehiculoRepository.save(vehiculo);
        return rentaRepository.save(renta);
    }

    @Transactional
    public Renta registrarDevolucion(Long rentaId, DevolucionRequest req) {
        Renta renta = rentaRepository.findById(rentaId)
                .orElseThrow(() -> new BusinessException("Renta no encontrada"));

        if (renta.getEstado() != EstadoRenta.ACTIVA) {
            throw new BusinessException("La renta ya fue finalizada anteriormente");
        }

        renta.setFechaDevolucionReal(req.fechaDevolucion());
        renta.setEstado(EstadoRenta.FINALIZADA);

        Vehiculo vehiculo = renta.getVehiculo();
        vehiculo.setEstado(req.tieneFallaMecanica() ? EstadoVehiculo.FALLA_MECANICA : EstadoVehiculo.DISPONIBLE);
        vehiculoRepository.save(vehiculo);

        return rentaRepository.save(renta);
    }
}