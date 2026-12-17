package com.axity.renta_vehiculos.service;

import com.axity.renta_vehiculos.dto.DevolucionRequest;
import com.axity.renta_vehiculos.dto.RentaRequest;
import com.axity.renta_vehiculos.entity.*;
import com.axity.renta_vehiculos.exception.BusinessException;
import com.axity.renta_vehiculos.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentaServiceTest {

    @Mock private RentaRepository rentaRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private VehiculoRepository vehiculoRepository;
    @Mock private EmpleadoRepository empleadoRepository;

    @InjectMocks
    private RentaService rentaService;

    private Cliente cliente;
    private Empleado empleado;
    private Vehiculo vehiculo;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombreCompleto("María Fernanda López");

        empleado = new Empleado();
        empleado.setId(1L);
        empleado.setNumeroEmpleado("EMP001");

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Económico");
        categoria.setTarifaDiaria(new BigDecimal("500.00"));

        vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        vehiculo.setMarca("Nissan");
        vehiculo.setModelo("Versa");
        vehiculo.setEstado(EstadoVehiculo.DISPONIBLE);
        vehiculo.setCategoria(categoria);
    }

    @Test
    void registrarRenta_Exitoso_CalculaMontoYCambiaEstadoARentado() {
        RentaRequest req = new RentaRequest(1L, 1L, 1L,
                LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 19));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(rentaRepository.save(any(Renta.class))).thenAnswer(i -> i.getArgument(0));

        Renta resultado = rentaService.registrarRenta(req);

        assertEquals(new BigDecimal("1500.00"), resultado.getMontoTotal());
        assertEquals(EstadoRenta.ACTIVA, resultado.getEstado());
        assertEquals(EstadoVehiculo.RENTADO, vehiculo.getEstado());
        verify(vehiculoRepository).save(vehiculo);
        verify(rentaRepository).save(any(Renta.class));
    }

    @Test
    void registrarRenta_FechasInvalidas_LanzaBusinessException() {
        RentaRequest req = new RentaRequest(1L, 1L, 1L,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 17));

        assertThrows(BusinessException.class, () -> rentaService.registrarRenta(req));
        verify(rentaRepository, never()).save(any());
    }

    @Test
    void registrarRenta_VehiculoNoDisponible_LanzaBusinessException() {
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        RentaRequest req = new RentaRequest(1L, 1L, 1L,
                LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 18));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));

        assertThrows(BusinessException.class, () -> rentaService.registrarRenta(req));
        verify(rentaRepository, never()).save(any());
    }

    @Test
    void registrarDevolucion_SinFalla_VehiculoDisponible() {
        Renta renta = new Renta();
        renta.setId(10L);
        renta.setEstado(EstadoRenta.ACTIVA);
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        renta.setVehiculo(vehiculo);

        DevolucionRequest req = new DevolucionRequest(LocalDate.of(2026, 12, 19), false);

        when(rentaRepository.findById(10L)).thenReturn(Optional.of(renta));
        when(rentaRepository.save(any(Renta.class))).thenAnswer(i -> i.getArgument(0));

        Renta resultado = rentaService.registrarDevolucion(10L, req);

        assertEquals(EstadoRenta.FINALIZADA, resultado.getEstado());
        assertEquals(EstadoVehiculo.DISPONIBLE, vehiculo.getEstado());
        verify(vehiculoRepository).save(vehiculo);
    }

    @Test
    void registrarDevolucion_ConFalla_VehiculoFallaMecanica() {
        Renta renta = new Renta();
        renta.setId(10L);
        renta.setEstado(EstadoRenta.ACTIVA);
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        renta.setVehiculo(vehiculo);

        DevolucionRequest req = new DevolucionRequest(LocalDate.of(2026, 12, 19), true);

        when(rentaRepository.findById(10L)).thenReturn(Optional.of(renta));
        when(rentaRepository.save(any(Renta.class))).thenAnswer(i -> i.getArgument(0));

        Renta resultado = rentaService.registrarDevolucion(10L, req);

        assertEquals(EstadoRenta.FINALIZADA, resultado.getEstado());
        assertEquals(EstadoVehiculo.FALLA_MECANICA, vehiculo.getEstado());
        verify(vehiculoRepository).save(vehiculo);
    }
}