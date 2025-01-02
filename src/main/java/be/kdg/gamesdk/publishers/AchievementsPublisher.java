package be.kdg.gamesdk.publishers;

import be.kdg.gamesdk.config.RabbitMQModuleTopology;
import be.kdg.gamesdk.config.events.EventCatalog;
import be.kdg.gamesdk.config.events.EventHeader;
import be.kdg.gamesdk.config.events.EventMessage;
import be.kdg.gamesdk.events.AchievementGameOverEvent;
import be.kdg.gamesdk.events.GameOverEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class AchievementsPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;



    public AchievementsPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        }

    public void publishAchievementsEvent(AchievementGameOverEvent eventWinner, AchievementGameOverEvent eventLoser) {

        // Create the event headers
        var eventHeader = EventHeader.builder()
                .eventID(UUID.randomUUID())
//                todo: match name with the event catalog
                .eventCatalog(EventCatalog.GAME_OVER_PLAYER_ACHIEVEMENT_EVENT)
                .build();
        try {


            EventMessage eventMessage = EventMessage.builder()
                    .eventHeader(eventHeader)
                    .eventBody(objectMapper.writeValueAsString(eventWinner))
                    .build();
            // Send the winner event
            rabbitTemplate.convertAndSend(
                    RabbitMQModuleTopology.ACH_EXCHANGE,
                    "user_finished_game_session",
                    eventMessage
            );

            log.info("Sent winner event to achievements context: "+eventMessage);

            // Send the loser event
            rabbitTemplate.convertAndSend(
                    RabbitMQModuleTopology.ACH_EXCHANGE,
                    "user_finished_game_session",
                    EventMessage.builder()
                            .eventHeader(eventHeader)
                            .eventBody(objectMapper.writeValueAsString(eventLoser))
                            .build()
            );
            log.info("Sent loser event to achievements context");

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event body", e);
        }
    }


    }


