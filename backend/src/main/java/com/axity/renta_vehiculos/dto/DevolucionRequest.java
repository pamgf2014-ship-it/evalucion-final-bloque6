package com.axity.renta_vehiculos.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DevolucionRequest(
    @NotNull(message = "La fecha de devolución es obligatoria") LocalDate fechaDevolucion,
    boolean tieneFallaMecanica
) {}
