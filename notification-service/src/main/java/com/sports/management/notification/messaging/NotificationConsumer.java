package com.sports.management.notification.messaging;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.slf4j.*;
import java.util.*;
@Component
public class NotificationConsumer {
    private static final Logger log=LoggerFactory.getLogger(NotificationConsumer.class);
    private final NotificationRepository repository;
    public NotificationConsumer(NotificationRepository repository){this.repository=repository;}
    @RabbitListener(queues=RabbitMQConfig.QUEUE_NOTIFICATION)
    public void handleMatchFinished(MatchFinishedEvent event){
        if(event==null||event.getMatchId()==null||!"MATCH_FINISHED".equals(event.getEvent()))throw new org.springframework.amqp.AmqpRejectAndDontRequeueException("Invalid match event");
        repository.saveAndFlush(event);
        log.info("Persisted MATCH_FINISHED matchId={}, tournamentId={}",event.getMatchId(),event.getTournamentId());
    }
    public List<MatchFinishedEvent> getEvents(){return repository.findAll();}
}
