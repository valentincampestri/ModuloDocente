package com.campusconnect.portaldocente.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de RabbitMQ para la publicación de eventos de dominio.
 * 
 * <p>Define los exchanges, colas y bindings necesarios para el sistema de mensajería.</p>
 */
@Configuration
@ConfigurationProperties(prefix = "spring.rabbitmq")
public class RabbitConfig {
    
    private static final Logger log = LoggerFactory.getLogger(RabbitConfig.class);

    // Nombres de los componentes de RabbitMQ
    public static final String EXCHANGE = "gradebook";           // topic exchange
    public static final String ROUTING_KEY_ACT_CLOSED = "act.closed";
    public static final String QUEUE_ACT_CLOSED = "gradebook.act.closed";
    
    // Propiedades configurables
    private String host;
    private int port;
    private String username;
    private String password;
    private String virtualHost;
    
    /**
     * @return Nombre del exchange utilizado para publicar eventos
     */
    public String getExchangeName() {
        return EXCHANGE;
    }

    @Bean
    public TopicExchange gradebookExchange() {
        return ExchangeBuilder
            .topicExchange(EXCHANGE)
            .durable(true)
            .build();
    }

    @Bean
    public Queue actClosedQueue() {
        return QueueBuilder.durable(QUEUE_ACT_CLOSED).build();
    }

    @Bean
    public Binding actClosedBinding() {
        return BindingBuilder
                .bind(actClosedQueue())
                .to(gradebookExchange())
                .with(ROUTING_KEY_ACT_CLOSED);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Configura el RabbitTemplate con las opciones necesarias.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        rabbitTemplate.setMandatory(true); // Habilita publisher-returns
        
        // Configuración de reintentos
        rabbitTemplate.setRetryTemplate(new org.springframework.retry.support.RetryTemplate());
        
        // Callback para mensajes no enrutados
        rabbitTemplate.setReturnsCallback(returned -> 
            log.warn("Mensaje no enrutado - Exchange: {}, RoutingKey: {}, ReplyCode: {}", 
                returned.getExchange(), 
                returned.getRoutingKey(),
                returned.getReplyCode())
        );
        
        return rabbitTemplate;
    }
    
    @Bean
    public org.springframework.amqp.rabbit.connection.CachingConnectionFactory connectionFactory() {
        org.springframework.amqp.rabbit.connection.CachingConnectionFactory factory = 
            new org.springframework.amqp.rabbit.connection.CachingConnectionFactory();
        
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(username);
        factory.setPassword(password);
        
        if (virtualHost != null && !virtualHost.trim().isEmpty()) {
            factory.setVirtualHost(virtualHost);
        }
        
        // Configuración de recuperación automática
        factory.setRequestedHeartBeat(30);
        factory.setConnectionTimeout(30000);
        
        return factory;
    }
    
    // Getters y Setters para propiedades configurables
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getVirtualHost() { return virtualHost; }
    public void setVirtualHost(String virtualHost) { this.virtualHost = virtualHost; }
}
