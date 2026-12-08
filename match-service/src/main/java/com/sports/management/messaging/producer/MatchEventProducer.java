package com.sports.management.messaging.producer;
import com.sports.management.messaging.config.RabbitMQConfig;
import com.sports.management.messaging.event.MatchFinishedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.slf4j.*;
@Component
@Profile("messaging")
public class MatchEventProducer {
    private static final Logger log = LoggerFactory.getLogger(MatchEventProducer.class);
    private final RabbitTemplate rabbitTemplate;
    public MatchEventProducer(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }
    public void publishMatchFinished(MatchFinishedEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event);
        log.info("Published MATCH_FINISHED: matchId={}", event.getMatchId());
    }
}
