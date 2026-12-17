package com.axity.renta_vehiculos.controller;

import com.axity.renta_vehiculos.dto.LoginRequest;
import com.axity.renta_vehiculos.dto.LoginResponse;
import com.axity.renta_vehiculos.entity.Empleado;
import com.axity.renta_vehiculos.repository.EmpleadoRepository;
import com.axity.renta_vehiculos.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(EmpleadoRepository empleadoRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Empleado empleado = empleadoRepository.findByNumeroEmpleado(request.numeroEmpleado())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), empleado.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(empleado.getNumeroEmpleado(), empleado.getRol());
        return new LoginResponse(token, empleado.getNumeroEmpleado(), empleado.getNombreCompleto(), empleado.getRol());
    }
}