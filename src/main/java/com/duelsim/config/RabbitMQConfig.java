package com.duelsim.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "duelsim.messaging.enabled", havingValue = "true", matchIfMissing = true)
public class RabbitMQConfig {

    public static final String MATCH_EXCHANGE = "match.exchange";
    public static final String MATCH_QUEUE = "match.created.queue";
    public static final String MATCH_ROUTING_KEY = "match.created";

    @Bean
    public Declarables matchTopology() {
        TopicExchange exchange = new TopicExchange(MATCH_EXCHANGE, true, false);
        Queue queue = QueueBuilder.durable(MATCH_QUEUE).build();
        Binding binding = BindingBuilder.bind(queue).to(exchange).with(MATCH_ROUTING_KEY);
        return new Declarables(exchange, queue, binding);
    }

    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin admin = new RabbitAdmin(connectionFactory);
        admin.setAutoStartup(true);
        return admin;
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
