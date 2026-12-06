package com.sports.management.messaging.config;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;
@Configuration
@Profile("messaging")
public class RabbitMQConfig {
    public static final String EXCHANGE = "sports.exchange";
    public static final String ROUTING_KEY = "match.finished";
    @Bean public TopicExchange sportsExchange() { return new TopicExchange(EXCHANGE); }
    @Bean public Queue notificationQueue() { return new Queue("sports.notification.queue", true); }
    @Bean public Binding notificationBinding(Queue notificationQueue, TopicExchange sportsExchange) { return BindingBuilder.bind(notificationQueue).to(sportsExchange).with(ROUTING_KEY); }
    @Bean public MessageConverter jsonMessageConverter() { return new JacksonJsonMessageConverter(); }
}
