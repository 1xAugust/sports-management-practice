package com.sports.management.notification.messaging;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.slf4j.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
@Component
public class NotificationConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);
    private final List<MatchFinishedEvent> events = new CopyOnWriteArrayList<>();
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATION)
    public void handleMatchFinished(MatchFinishedEvent event) {
        events.add(event);
        log.info("Received MATCH_FINISHED: matchId={}, tournamentId={}", event.getMatchId(), event.getTournamentId());
    }
    public List<MatchFinishedEvent> getEvents() { return new ArrayList<>(events); }
}
