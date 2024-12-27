package be.kdg.gamesdk.listeners;

import be.kdg.gamesdk.commands.StartGameSessionCommand;
import be.kdg.gamesdk.dtos.PlayerDTO;
import be.kdg.gamesdk.config.events.EventMessage;
import be.kdg.gamesdk.usecases.StartGameSessionUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StartGameCommandHandler {

    private final StartGameSessionUseCase startGameSessionUseCase;
    private final ObjectMapper objectMapper;

    public StartGameCommandHandler(StartGameSessionUseCase startGameSessionUseCase, ObjectMapper objectMapper) {
        this.startGameSessionUseCase = startGameSessionUseCase;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "#{rabbitMQModuleTopology.startGameQueueName}", messageConverter = "#{jackson2JsonMessageConverter}")
    public void handleStartGame(EventMessage eventMessage) {
        log.info("Received Start Game Event: {}", eventMessage);

        try {
            JsonNode rootNode = objectMapper.readTree(eventMessage.getEventBody());
            PlayerDTO player1 = objectMapper.treeToValue(rootNode.path("player1"), PlayerDTO.class);
            PlayerDTO player2 = objectMapper.treeToValue(rootNode.path("player2"), PlayerDTO.class);

            StartGameSessionCommand command = new StartGameSessionCommand(player1, player2);
            startGameSessionUseCase.startGameSession(command);

            log.info("Processed Start Game Command: {}", command);
        } catch (JsonProcessingException e) {
            log.error("Error processing Start Game command: {}", eventMessage, e);
            throw new RuntimeException(e);
        }
    }
}
