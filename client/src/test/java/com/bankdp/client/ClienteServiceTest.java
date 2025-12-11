package com.bankdp.client;


import com.bankdp.client.application.service.ClienteService;
import com.bankdp.client.domain.Cliente;
import com.bankdp.client.domain.Persona;
import com.bankdp.client.dto.ClientDTO;
import com.bankdp.client.dto.ClientResponseDTO;
import com.bankdp.client.exception.ClienteNotFoundException;
import com.bankdp.client.exception.DuplicateClienteException;
import com.bankdp.client.infrastructure.mapper.ClienteMapper;
import com.bankdp.client.infrastructure.repository.ClienteRepository;
import com.bankdp.client.messaging.ClienteEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas Unitarias para ClienteService
 * Implementa F5: Prueba unitaria para la entidad de dominio Cliente
 *
 * Aplica:
 * - Patrón AAA (Arrange-Act-Assert)
 * - Mocking con Mockito
 * - Cobertura de casos de éxito y error
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias de ClienteService")
class ClienteServiceTest {

	@Mock
	private ClienteRepository clienteRepository;

	@Mock
	private ClienteMapper clienteMapper;

	@Mock
	private ClienteEventPublisher eventPublisher;

	@Mock
	private BCryptPasswordEncoder passwordEncoder;

	@InjectMocks
	private ClienteService clienteService;

	private Cliente clienteTest;
	private ClientDTO clienteDTOTest;
	private ClientResponseDTO clienteResponseDTOTest;

	@BeforeEach
	void setUp() {
		// Arrange - Preparar datos de prueba
		Persona persona = Persona.builder()
				.id(1L)
				.nombre("Juan Pérez")
				.genero("Masculino")
				.edad(30)
				.identificacion("1234567890")
				.direccion("Calle Principal 123")
				.telefono("0999999999")
				.build();

		clienteTest = Cliente.builder()
				.id(1L)
				.clienteId("CLI001")
				.contrasena("$2a$10$hashedPassword")
				.estado(true)
				.persona(persona)
				.build();

		clienteDTOTest = ClientDTO.builder()
				.clienteId("CLI001")
				.contrasena("password123")
				.estado(true)
				.build();

		clienteResponseDTOTest = ClientResponseDTO.builder()
				.id(1L)
				.clienteId("CLI001")
				.nombre("Juan Pérez")
				.estado(true)
				.build();
	}

	@Test
	@DisplayName("Debe obtener todos los clientes exitosamente")
	void debeObtenerTodosLosClientes() {
		// Arrange
		List<Cliente> clientes = Arrays.asList(clienteTest);
		when(clienteRepository.findAll()).thenReturn(clientes);
		when(clienteMapper.toResponseDTO(any(Cliente.class))).thenReturn(clienteResponseDTOTest);

		// Act
		List<ClientResponseDTO> resultado = clienteService.obtenerTodos();

		// Assert
		assertNotNull(resultado);
		assertEquals(1, resultado.size());
		assertEquals("CLI001", resultado.get(0).getClienteId());
		verify(clienteRepository, times(1)).findAll();
		verify(clienteMapper, times(1)).toResponseDTO(any(Cliente.class));
	}

	@Test
	@DisplayName("Debe obtener un cliente por ID exitosamente")
	void debeObtenerClientePorId() {
		// Arrange
		when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTest));
		when(clienteMapper.toResponseDTO(clienteTest)).thenReturn(clienteResponseDTOTest);

		// Act
		ClientResponseDTO resultado = clienteService.obtenerPorId(1L);

		// Assert
		assertNotNull(resultado);
		assertEquals("CLI001", resultado.getClienteId());
		assertEquals("Juan Pérez", resultado.getNombre());
		verify(clienteRepository, times(1)).findById(1L);
	}

	@Test
	@DisplayName("Debe lanzar excepción cuando cliente no existe por ID")
	void debeLanzarExcepcionCuandoClienteNoExistePorId() {
		// Arrange
		when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ClienteNotFoundException.class, () -> {
			clienteService.obtenerPorId(999L);
		});
		verify(clienteRepository, times(1)).findById(999L);
	}

	@Test
	@DisplayName("Debe crear un cliente exitosamente")
	void debeCrearClienteExitosamente() {
		// Arrange
		when(clienteRepository.existsByClienteId(anyString())).thenReturn(false);
		when(clienteRepository.existsByPersonaIdentificacion(anyString())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hashedPassword");
		when(clienteMapper.toEntity(any(ClientDTO.class))).thenReturn(clienteTest);
		when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteTest);
		when(clienteMapper.toResponseDTO(any(Cliente.class))).thenReturn(clienteResponseDTOTest);

		// Act
		ClientResponseDTO resultado = clienteService.crear(clienteDTOTest);

		// Assert
		assertNotNull(resultado);
		assertEquals("CLI001", resultado.getClienteId());
		verify(clienteRepository, times(1)).save(any(Cliente.class));
		verify(eventPublisher, times(1)).publishClienteCreado(any(Cliente.class));
	}

	@Test
	@DisplayName("Debe lanzar excepción cuando clienteId ya existe")
	void debeLanzarExcepcionCuandoClienteIdYaExiste() {
		// Arrange
		when(clienteRepository.existsByClienteId("CLI001")).thenReturn(true);

		// Act & Assert
		assertThrows(DuplicateClienteException.class, () -> {
			clienteService.crear(clienteDTOTest);
		});
		verify(clienteRepository, never()).save(any(Cliente.class));
		verify(eventPublisher, never()).publishClienteCreado(any(Cliente.class));
	}

	@Test
	@DisplayName("Debe lanzar excepción cuando identificación ya existe")
	void debeLanzarExcepcionCuandoIdentificacionYaExiste() {
		// Arrange
		when(clienteRepository.existsByClienteId(anyString())).thenReturn(false);
		when(clienteRepository.existsByPersonaIdentificacion(anyString())).thenReturn(true);

		// Act & Assert
		assertThrows(DuplicateClienteException.class, () -> {
			clienteService.crear(clienteDTOTest);
		});
		verify(clienteRepository, never()).save(any(Cliente.class));
	}

	@Test
	@DisplayName("Debe actualizar un cliente exitosamente")
	void debeActualizarClienteExitosamente() {
		// Arrange
		when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTest));
		when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteTest);
		when(clienteMapper.toResponseDTO(any(Cliente.class))).thenReturn(clienteResponseDTOTest);

		// Act
		ClientResponseDTO resultado = clienteService.actualizar(1L, clienteDTOTest);

		// Assert
		assertNotNull(resultado);
		verify(clienteRepository, times(1)).save(any(Cliente.class));
		verify(eventPublisher, times(1)).publishClienteActualizado(any(Cliente.class));
	}

	@Test
	@DisplayName("Debe eliminar un cliente exitosamente")
	void debeEliminarClienteExitosamente() {
		// Arrange
		when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTest));
		doNothing().when(clienteRepository).delete(any(Cliente.class));

		// Act
		clienteService.eliminar(1L);

		// Assert
		verify(clienteRepository, times(1)).delete(clienteTest);
		verify(eventPublisher, times(1)).publishClienteEliminado(clienteTest);
	}

	@Test
	@DisplayName("Debe validar correctamente los datos del cliente")
	void debeValidarDatosDelCliente() {
		// Arrange
		Cliente clienteInvalido = Cliente.builder()
				.clienteId("")
				.contrasena("password")
				.build();

		// Act & Assert
		assertThrows(IllegalArgumentException.class, () -> {
			clienteInvalido.validate();
		});
	}

	@Test
	@DisplayName("Debe activar y desactivar cliente correctamente")
	void debeActivarYDesactivarCliente() {
		// Arrange
		Cliente cliente = Cliente.builder()
				.clienteId("CLI001")
				.estado(false)
				.build();

		// Act
		cliente.activar();

		// Assert
		assertTrue(cliente.estaActivo());

		// Act
		cliente.desactivar();

		// Assert
		assertFalse(cliente.estaActivo());
	}
}