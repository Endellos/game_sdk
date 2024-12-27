package be.kdg.gamesdk.publishers;

import be.kdg.gamesdk.config.RabbitMQModuleTopology;
import be.kdg.gamesdk.config.events.EventCatalog;
import be.kdg.gamesdk.config.events.EventHeader;
import be.kdg.gamesdk.config.events.EventMessage;
import be.kdg.gamesdk.events.AnalysisGameOverEvent;
import be.kdg.gamesdk.events.GameOverEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AnalyticsPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String gameName;

    public AnalyticsPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper, @Value("${game.name}") String gameName) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.gameName = gameName;
    }

    public void publishAnalyticsEvent(GameOverEvent gameOverEvent) {
        AnalysisGameOverEvent analysisGameOverEvent = convertToAnalysisGameOverEvent(gameOverEvent);

        EventHeader eventHeader = EventHeader.builder()
                .eventID(UUID.randomUUID())
                .eventCatalog(EventCatalog.GAME_OVER_STATISTICS_EVENT)
                .build();

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQModuleTopology.DATA_ANALYTICS_EXCHANGE,
                    "game.over",
                    EventMessage.builder()
                            .eventHeader(eventHeader)
                            .eventBody(objectMapper.writeValueAsString(analysisGameOverEvent))
                            .build()
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event body", e);
        }
    }

    private AnalysisGameOverEvent convertToAnalysisGameOverEvent(GameOverEvent gameOverEvent) {
        return new AnalysisGameOverEvent(
                gameOverEvent.gameSessionId(),
                gameName, // Use injected gameName here
                gameOverEvent.winnerId(),
                gameOverEvent.loserId(),
                gameOverEvent.startTime(),
                gameOverEvent.endTime(),
                gameOverEvent.winnerMoves().size(),
                gameOverEvent.loserMoves().size(),
                gameOverEvent.winnerId()
        );
    }
}
