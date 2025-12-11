package com.bankdp.client.messaging;

import com.bankdp.client.domain.Cliente;
import com.bankdp.client.infrastructure.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishClienteCreado(Cliente cliente) {
        try {
            Map<String, Object> event = buildClienteEvent("CLIENTE_CREADO", cliente);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CLIENTE_EXCHANGE,
                    RabbitMQConfig.CLIENTE_ROUTING_KEY,
                    event
            );
            log.info("Evento CLIENTE_CREADO publicado para clienteId: {}", cliente.getClienteId());
        } catch (Exception e) {
            log.error("Error al publicar evento CLIENTE_CREADO: ", e);
        }
    }

    public void publishClienteActualizado(Cliente cliente) {
        try {
            Map<String, Object> event = buildClienteEvent("CLIENTE_ACTUALIZADO", cliente);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CLIENTE_EXCHANGE,
                    RabbitMQConfig.CLIENTE_ROUTING_KEY,
                    event
            );
            log.info("Evento CLIENTE_ACTUALIZADO publicado para clienteId: {}", cliente.getClienteId());
        } catch (Exception e) {
            log.error("Error al publicar evento CLIENTE_ACTUALIZADO: ", e);
        }
    }

    public void publishClienteEliminado(Cliente cliente) {
        try {
            Map<String, Object> event = buildClienteEvent("CLIENTE_ELIMINADO", cliente);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CLIENTE_EXCHANGE,
                    RabbitMQConfig.CLIENTE_ROUTING_KEY,
                    event
            );
            log.info("Evento CLIENTE_ELIMINADO publicado para clienteId: {}", cliente.getClienteId());
        } catch (Exception e) {
            log.error("Error al publicar evento CLIENTE_ELIMINADO: ", e);
        }
    }

    private Map<String, Object> buildClienteEvent(String eventType, Cliente cliente) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("clienteId", cliente.getClienteId());
        event.put("nombre", cliente.getNombreCompleto());
        event.put("identificacion", cliente.getIdentificacion());
        event.put("estado", cliente.getEstado());
        return event;
    }
}

