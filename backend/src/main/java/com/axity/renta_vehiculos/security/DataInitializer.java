package com.axity.renta_vehiculos.security;

import com.axity.renta_vehiculos.repository.EmpleadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        empleadoRepository.findByNumeroEmpleado("EMP001").ifPresent(emp -> {
            if (emp.getPasswordHash().startsWith("$2a$10$REPLACE")) {
                emp.setPasswordHash(passwordEncoder.encode("admin123"));
                empleadoRepository.save(emp);
            }
        });
    }
}