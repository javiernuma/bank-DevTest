package com.bankdp.client.application.service;

import com.bankdp.client.domain.Cliente;
import com.bankdp.client.dto.ClientDTO;
import com.bankdp.client.dto.ClientResponseDTO;
import com.bankdp.client.exception.ClienteNotFoundException;
import com.bankdp.client.exception.DuplicateClienteException;
import com.bankdp.client.infrastructure.mapper.ClienteMapper;
import com.bankdp.client.infrastructure.repository.ClienteRepository;
import com.bankdp.client.messaging.ClienteEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ClienteEventPublisher eventPublisher;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> obtenerTodos() {
        log.info("Obteniendo todos los clientes");
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO obtenerPorId(Long id) {
        log.info("Obteniendo cliente por ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Cliente no encontrado con ID: " + id));
        return clienteMapper.toResponseDTO(cliente);
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO obtenerPorClienteId(String clienteId) {
        log.info("Obteniendo cliente por clienteId: {}", clienteId);
        Cliente cliente = clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException("Cliente no encontrado con clienteId: " + clienteId));
        return clienteMapper.toResponseDTO(cliente);
    }

    public ClientResponseDTO crear(ClientDTO clienteDTO) {
        log.info("Creando nuevo cliente: {}", clienteDTO.getClienteId());

        if (clienteRepository.existsByClienteId(clienteDTO.getClienteId())) {
            throw new DuplicateClienteException("Ya existe un cliente con clienteId: " + clienteDTO.getClienteId());
        }

        if (clienteRepository.existsByPersonaIdentificacion(clienteDTO.getPersona().getIdentificacion())) {
            throw new DuplicateClienteException("Ya existe un cliente con identificación: " + clienteDTO.getPersona().getIdentificacion());
        }

        String contrasenaEncriptada = passwordEncoder.encode(clienteDTO.getContrasena());
        clienteDTO.setContrasena(contrasenaEncriptada);

        Cliente cliente = clienteMapper.toEntity(clienteDTO);
        cliente.validate();

        Cliente clienteGuardado = clienteRepository.save(cliente);
        log.info("Cliente creado exitosamente con ID: {}", clienteGuardado.getId());

        eventPublisher.publishClienteCreado(clienteGuardado);

        return clienteMapper.toResponseDTO(clienteGuardado);
    }

    public ClientResponseDTO actualizar(Long id, ClientDTO clienteDTO) {
        log.info("Actualizando cliente ID: {}", id);

        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Cliente no encontrado con ID: " + id));

        if (!clienteExistente.getClienteId().equals(clienteDTO.getClienteId())) {
            if (clienteRepository.existsByClienteId(clienteDTO.getClienteId())) {
                throw new DuplicateClienteException("Ya existe un cliente con clienteId: " + clienteDTO.getClienteId());
            }
        }

        if (!clienteExistente.getIdentificacion().equals(clienteDTO.getPersona().getIdentificacion())) {
            if (clienteRepository.existsByPersonaIdentificacion(clienteDTO.getPersona().getIdentificacion())) {
                throw new DuplicateClienteException("Ya existe un cliente con identificación: " + clienteDTO.getPersona().getIdentificacion());
            }
        }

        clienteExistente.setClienteId(clienteDTO.getClienteId());
        clienteExistente.setEstado(clienteDTO.getEstado());

        clienteExistente.getPersona().setNombre(clienteDTO.getPersona().getNombre());
        clienteExistente.getPersona().setGenero(clienteDTO.getPersona().getGenero());
        clienteExistente.getPersona().setEdad(clienteDTO.getPersona().getEdad());
        clienteExistente.getPersona().setIdentificacion(clienteDTO.getPersona().getIdentificacion());
        clienteExistente.getPersona().setDireccion(clienteDTO.getPersona().getDireccion());
        clienteExistente.getPersona().setTelefono(clienteDTO.getPersona().getTelefono());

        if (clienteDTO.getContrasena() != null && !clienteDTO.getContrasena().isEmpty()) {
            String contrasenaEncriptada = passwordEncoder.encode(clienteDTO.getContrasena());
            clienteExistente.setContrasena(contrasenaEncriptada);
        }

        Cliente clienteActualizado = clienteRepository.save(clienteExistente);
        log.info("Cliente actualizado exitosamente ID: {}", clienteActualizado.getId());

        eventPublisher.publishClienteActualizado(clienteActualizado);

        return clienteMapper.toResponseDTO(clienteActualizado);
    }

    public ClientResponseDTO actualizarParcial(Long id, ClientDTO clienteDTO) {
        log.info("Actualizando parcialmente cliente ID: {}", id);

        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Cliente no encontrado con ID: " + id));

        if (clienteDTO.getEstado() != null) {
            clienteExistente.setEstado(clienteDTO.getEstado());
        }

        if (clienteDTO.getContrasena() != null && !clienteDTO.getContrasena().isEmpty()) {
            String contrasenaEncriptada = passwordEncoder.encode(clienteDTO.getContrasena());
            clienteExistente.setContrasena(contrasenaEncriptada);
        }

        if (clienteDTO.getPersona() != null) {
            if (clienteDTO.getPersona().getNombre() != null) {
                clienteExistente.getPersona().setNombre(clienteDTO.getPersona().getNombre());
            }
            if (clienteDTO.getPersona().getDireccion() != null) {
                clienteExistente.getPersona().setDireccion(clienteDTO.getPersona().getDireccion());
            }
            if (clienteDTO.getPersona().getTelefono() != null) {
                clienteExistente.getPersona().setTelefono(clienteDTO.getPersona().getTelefono());
            }
        }

        Cliente clienteActualizado = clienteRepository.save(clienteExistente);
        log.info("Cliente actualizado parcialmente ID: {}", clienteActualizado.getId());

        eventPublisher.publishClienteActualizado(clienteActualizado);

        return clienteMapper.toResponseDTO(clienteActualizado);
    }

    public void eliminar(Long id) {
        log.info("Eliminando cliente ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException("Cliente no encontrado con ID: " + id));

        eventPublisher.publishClienteEliminado(cliente);

        clienteRepository.delete(cliente);
        log.info("Cliente eliminado exitosamente ID: {}", id);
    }
}
