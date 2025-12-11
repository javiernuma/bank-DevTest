package com.bankdp.cuenta.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de RabbitMQ para Cuenta-Service
 * Configura el consumo de eventos desde Cliente-Service
 */
@Configuration
@EnableRabbit
public class RabbitMQConfig {

    // Constantes para Queue, Exchange y Routing Key
    public static final String CLIENTE_EXCHANGE = "cliente.exchange";
    public static final String CLIENTE_QUEUE = "cliente.queue";
    public static final String CLIENTE_ROUTING_KEY = "cliente.events";

    /**
     * Define el Exchange para eventos de cliente
     */
    @Bean
    public TopicExchange clienteExchange() {
        return new TopicExchange(CLIENTE_EXCHANGE);
    }

    /**
     * Define la Queue para recibir eventos de cliente
     * Configurada como durable para persistir mensajes
     */
    @Bean
    public Queue clienteQueue() {
        return QueueBuilder.durable(CLIENTE_QUEUE)
                .withArgument("x-message-ttl", 86400000) // 24 horas TTL
                .build();
    }

    /**
     * Enlaza la Queue con el Exchange usando el Routing Key
     */
    @Bean
    public Binding clienteBinding(Queue clienteQueue, TopicExchange clienteExchange) {
        return BindingBuilder
                .bind(clienteQueue)
                .to(clienteExchange)
                .with(CLIENTE_ROUTING_KEY);
    }

    /**
     * Conversor de mensajes a JSON
     * Permite serializar/deserializar objetos automáticamente
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Template para enviar mensajes (si fuera necesario)
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}