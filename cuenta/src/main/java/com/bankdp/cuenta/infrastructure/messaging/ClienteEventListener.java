package com.bankdp.cuenta.infrastructure.messaging;

import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.infrastructure.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Listener para eventos de Cliente desde RabbitMQ
 * Procesa eventos CREADO, ACTUALIZADO y ELIMINADO de clientes
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteEventListener {

    private final CuentaRepository cuentaRepository;

    /**
     * Escucha eventos de la cola cliente.queue
     * Procesa los eventos según su tipo
     */
    @RabbitListener(queues = "cliente.queue")
    public void handleClienteEvent(Map<String, Object> event) {
        try {
            String eventType = (String) event.get("eventType");
            String clienteId = (String) event.get("clienteId");
            String timestamp = (String) event.get("timestamp");

            log.info("📨 Evento recibido: {} para cliente: {} en {}",
                    eventType, clienteId, timestamp);

            switch (eventType) {
                case "CLIENTE_CREADO":
                    handleClienteCreado(event);
                    break;

                case "CLIENTE_ACTUALIZADO":
                    handleClienteActualizado(event);
                    break;

                case "CLIENTE_ELIMINADO":
                    handleClienteEliminado(event);
                    break;

                default:
                    log.warn("⚠️ Tipo de evento desconocido: {}", eventType);
            }

        } catch (Exception e) {
            log.error("❌ Error procesando evento de cliente: ", e);
        }
    }

    /**
     * Procesa evento de cliente creado
     * Por ahora solo registra, pero podría inicializar datos
     */
    private void handleClienteCreado(Map<String, Object> event) {
        String clienteId = (String) event.get("clienteId");
        String nombre = (String) event.get("nombre");

        log.info("Cliente creado: {} - {}", clienteId, nombre);
        log.info("   Ahora puede crear cuentas para este cliente");
    }

    /**
     * Procesa evento de cliente actualizado
     * Actualiza información relacionada si es necesario
     */
    private void handleClienteActualizado(Map<String, Object> event) {
        String clienteId = (String) event.get("clienteId");
        Boolean estado = (Boolean) event.get("estado");

        log.info("Cliente actualizado: {} - Estado: {}", clienteId, estado);

        // Si el cliente fue desactivado, se podria desactivar sus cuentas
        if (Boolean.FALSE.equals(estado)) {
            List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);

            if (!cuentas.isEmpty()) {
                log.info("Cliente desactivado. Evaluando {} cuentas asociadas",
                        cuentas.size());

                 cuentas.forEach(cuenta -> {
                     cuenta.setEstado(false);
                     cuentaRepository.save(cuenta);
                 });
                 log.info("Cuentas desactivadas para cliente: {}", clienteId);
            }
        }
    }

    /**
     * Procesa evento de cliente eliminado
     * Maneja la lógica de eliminación en cascada o restricción
     */
    private void handleClienteEliminado(Map<String, Object> event) {
        String clienteId = (String) event.get("clienteId");

        log.warn("Cliente eliminado: {}", clienteId);

        // Buscar cuentas asociadas
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);

        if (!cuentas.isEmpty()) {
            log.warn("ALERTA: Cliente eliminado tiene {} cuentas activas",
                    cuentas.size());

            cuentas.forEach(cuenta -> {
                if (cuenta.getEstado()) {
                    log.info("Desactivando cuenta: {} (Saldo: {})",
                            cuenta.getNumeroCuenta(), cuenta.getSaldoActual());
                    cuenta.setEstado(false);
                    cuentaRepository.save(cuenta);
                }
            });

            log.info("Cuentas desactivadas para cliente eliminado: {}", clienteId);

        } else {
            log.info("Cliente eliminado sin cuentas asociadas");
        }
    }
}