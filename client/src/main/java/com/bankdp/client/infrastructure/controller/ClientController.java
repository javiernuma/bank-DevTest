package com.bankdp.client.infrastructure.controller;

import com.bankdp.client.application.service.ClienteService;
import com.bankdp.client.dto.ClientDTO;
import com.bankdp.client.dto.ClientResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para Cliente
 * Implementa los endpoints del API según REST Best Practices
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ClientController {

    private final ClienteService clienteService;

    /**
     * GET /api/clientes - Obtener todos los clientes
     */
    @GetMapping
    public ResponseEntity<List<ClientResponseDTO>> obtenerTodos() {
        log.info("GET /api/clientes - Obteniendo todos los clientes");
        List<ClientResponseDTO> clientes = clienteService.obtenerTodos();
        return ResponseEntity.ok(clientes);
    }

    /**
     * GET /api/clientes/{id} - Obtener cliente por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/clientes/{} - Obteniendo cliente por ID", id);
        ClientResponseDTO cliente = clienteService.obtenerPorId(id);
        return ResponseEntity.ok(cliente);
    }

    /**
     * GET /api/clientes/by-cliente-id/{clienteId} - Obtener cliente por clienteId
     */
    @GetMapping("/by-cliente-id/{clienteId}")
    public ResponseEntity<ClientResponseDTO> obtenerPorClienteId(@PathVariable String clienteId) {
        log.info("GET /api/clientes/by-cliente-id/{} - Obteniendo cliente por clienteId", clienteId);
        ClientResponseDTO cliente = clienteService.obtenerPorClienteId(clienteId);
        return ResponseEntity.ok(cliente);
    }

    /**
     * POST /api/clientes - Crear nuevo cliente
     */
    @PostMapping
    public ResponseEntity<ClientResponseDTO> crear(@Valid @RequestBody ClientDTO clienteDTO) {
        log.info("POST /api/clientes - Creando nuevo cliente: {}", clienteDTO.getClienteId());
        ClientResponseDTO clienteCreado = clienteService.crear(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteCreado);
    }

    /**
     * PUT /api/clientes/{id} - Actualizar cliente completo
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClientDTO clienteDTO) {
        log.info("PUT /api/clientes/{} - Actualizando cliente", id);
        ClientResponseDTO clienteActualizado = clienteService.actualizar(id, clienteDTO);
        return ResponseEntity.ok(clienteActualizado);
    }

    /**
     * PATCH /api/clientes/{id} - Actualizar cliente parcialmente
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> actualizarParcial(
            @PathVariable Long id,
            @RequestBody ClientDTO clienteDTO) {
        log.info("PATCH /api/clientes/{} - Actualizando parcialmente cliente", id);
        ClientResponseDTO clienteActualizado = clienteService.actualizarParcial(id, clienteDTO);
        return ResponseEntity.ok(clienteActualizado);
    }

    /**
     * DELETE /api/clientes/{id} - Eliminar cliente
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/clientes/{} - Eliminando cliente", id);
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}