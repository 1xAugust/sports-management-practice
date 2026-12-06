package com.sports.management.notification.messaging;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;
@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "sports.exchange";
    public static final String QUEUE_NOTIFICATION = "sports.notification.queue";
    public static final String ROUTING_KEY_FINISHED = "match.finished";
    @Bean public TopicExchange sportsExchange() { return new TopicExchange(EXCHANGE_NAME); }
    @Bean public Queue notificationQueue() { return new Queue(QUEUE_NOTIFICATION, true); }
    @Bean public Binding notificationBinding(Queue notificationQueue, TopicExchange sportsExchange) { return BindingBuilder.bind(notificationQueue).to(sportsExchange).with(ROUTING_KEY_FINISHED); }
    @Bean public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter("com.sports.management.messaging.event", "com.sports.management.notification.messaging");
        converter.setTypePrecedence(JacksonJavaTypeMapper.TypePrecedence.INFERRED);
        return converter;
    }
}
