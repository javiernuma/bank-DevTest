package com.bankdp.cuenta.infrastructure.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Cliente REST para comunicación con Cliente Service
 * Implementa comunicación síncrona entre microservicios
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteServiceClient {

    @Value("${cliente.service.url:http://cliente-service:8081}")
    private String clienteServiceUrl;

    private final RestTemplate restTemplate;

    /**
     * Obtiene información de un cliente por su clienteId
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerClientePorClienteId(String clienteId) {
        String url = clienteServiceUrl + "/api/clientes/by-cliente-id/" + clienteId;

        try {
            log.info("Consultando cliente en: {}", url);
            return restTemplate.getForObject(url, Map.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.error("Cliente no encontrado: {}", clienteId);
            throw new RuntimeException("Cliente no encontrado: " + clienteId);
        } catch (Exception e) {
            log.error("Error al consultar cliente service: ", e);
            throw new RuntimeException("Error al comunicarse con cliente service", e);
        }
    }

    /**
     * Verifica si un cliente existe
     */
    public boolean existeCliente(String clienteId) {
        try {
            obtenerClientePorClienteId(clienteId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
