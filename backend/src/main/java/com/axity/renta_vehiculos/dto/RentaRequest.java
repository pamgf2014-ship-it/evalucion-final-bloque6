package com.axity.renta_vehiculos.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RentaRequest(
    @NotNull(message = "El cliente es obligatorio") Long clienteId,
    @NotNull(message = "El vehículo es obligatorio") Long vehiculoId,
    @NotNull(message = "El empleado es obligatorio") Long empleadoId,
    @NotNull(message = "La fecha de inicio es obligatoria") LocalDate fechaInicio,
    @NotNull(message = "La fecha de fin es obligatoria") LocalDate fechaFin
) {}