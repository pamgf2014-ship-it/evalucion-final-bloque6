package com.axity.renta_vehiculos.controller;

import com.axity.renta_vehiculos.entity.Cliente;
import com.axity.renta_vehiculos.exception.BusinessException;
import com.axity.renta_vehiculos.repository.ClienteRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado"));
    }

    @PostMapping
    public Cliente crear(@RequestBody Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Long id, @RequestBody Cliente datos) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado"));
        cliente.setNombreCompleto(datos.getNombreCompleto());
        cliente.setDireccion(datos.getDireccion());
        cliente.setFechaNacimiento(datos.getFechaNacimiento());
        cliente.setTelefono(datos.getTelefono());
        return clienteRepository.save(cliente);
    }
}