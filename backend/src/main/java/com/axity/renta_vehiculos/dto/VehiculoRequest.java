package com.axity.renta_vehiculos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehiculoRequest(
    @NotBlank String marca,
    @NotBlank String modelo,
    @NotNull @Min(1990) Integer anio,
    @NotBlank String placas,
    @NotBlank String color,
    @NotNull Long categoriaId
) {}