package com.axity.renta_vehiculos.dto;

public record LoginResponse(
    String token,
    String numeroEmpleado,
    String nombreCompleto,
    String rol
) {}
