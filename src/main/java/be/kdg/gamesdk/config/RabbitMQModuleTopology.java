package be.kdg.gamesdk.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;

@Configuration

public class RabbitMQModuleTopology {



    private final String gameRoutingKey;

    // Dynamic queue name
    public final String matchmakingQueue;

    public RabbitMQModuleTopology(@Value("${game.name}") String gameName) {
        this.gameRoutingKey = RoutingKeyTransformer.transformGameNameToQueueName(gameName);
        this.matchmakingQueue = gameRoutingKey + ".match_making_q";
    }

    public String getMatchmakingQueue() {
        return matchmakingQueue;
    }


    public static final String ACH_QUEUE = "user_finished_game_session_q";
    public static final String ACH_EXCHANGE = "achievement_exchange";

    // Constants for Data Analytics
    public static final String DATA_ANALYTICS_QUEUE = "data_analytics_q";
    public static final String DATA_ANALYTICS_EXCHANGE = "data_analytics_exchange";


    @Autowired
    private AmqpAdmin amqpAdmin;




    // LOBBY EXCHANGE AND QUEUE ----------------------------------------------------------------------------------

    @Bean
    @Lazy
    TopicExchange lobbyExchange() {
        TopicExchange exchange = new TopicExchange("lobby_exchange");
        amqpAdmin.declareExchange(exchange);
        return exchange;
    }

    @Bean
    @Lazy
    Queue lobbyQueue() {
        Queue queue = new Queue(getMatchmakingQueue(), false);
        amqpAdmin.declareQueue(queue);
        return queue;
    }

    @Bean
    @Lazy
    Binding bindLobbyExchangeToMatchMakingQueue() {
        Binding binding = BindingBuilder.bind(lobbyQueue())
                .to(lobbyExchange())
                .with("game." + gameRoutingKey + ".matchmaking");
        amqpAdmin.declareBinding(binding);
        return binding;
    }

    // Achievement EXCHANGE AND QUEUE ----------------------------------------------------------------------------------
    @Bean
    @Lazy
    TopicExchange achievementExchange() {
        TopicExchange exchange = new TopicExchange(ACH_EXCHANGE);
        amqpAdmin.declareExchange(exchange);
        return exchange;
    }


    @Bean
    @Lazy
    Queue userFinishedAGameSessionQueue() {
        Queue queue = new Queue(ACH_QUEUE, false);
        amqpAdmin.declareQueue(queue);
        return queue;
    }



    @Bean
    @Lazy
    Binding bindAchievementExchangeToUserFinishedGameSessionQueue() {
        Binding binding = BindingBuilder.bind(userFinishedAGameSessionQueue())
                .to(achievementExchange())
                .with("user_finished_game_session");
        amqpAdmin.declareBinding(binding);
        return binding;
    }

    // Data analytics EXCHANGE AND QUEUE ----------------------------------------------------------------------------------



    @Bean
    @Lazy
    DirectExchange dataAnalyticsExchange() {
        DirectExchange exchange = new DirectExchange(DATA_ANALYTICS_EXCHANGE);
        amqpAdmin.declareExchange(exchange);
        return exchange;
    }

    @Bean
    @Lazy
    Queue dataAnalyticsQueue() {
        Queue queue = new Queue(DATA_ANALYTICS_QUEUE, false);
        amqpAdmin.declareQueue(queue);
        return queue;
    }

    @Bean
    @Lazy
    Binding bindDataAnalyticsExchangeToQueue() {
        Binding binding = BindingBuilder.bind(dataAnalyticsQueue())
                .to(dataAnalyticsExchange())
                .with("game.over");
        amqpAdmin.declareBinding(binding);
        return binding;
    }


//    public static final String LOBBY_EXCHANGE = "lobby-commands";
//    public static final String LOBBY_QUEUE = "lobby-queue";
//
//    public static final String ACHIEVEMENTS_EXCHANGE = "achievements-events";
//
//    public static final String ACHIEVEMENTS_QUEUE = "achievements-queue";
//
//
//
//
//
////    }
//
//    @Bean
//    TopicExchange lobbyEventsTopicExchange() {
//        return new TopicExchange(LOBBY_EXCHANGE);
//    }
//    @Bean
//    Queue lobbyEventsQueue() {
//        return new Queue(LOBBY_QUEUE);
//    }
//
//    @Bean
//    Binding bindLobbyQueueToTopic(TopicExchange lobbyTopicExchange, Queue lobbyQueue) {
//        return BindingBuilder.bind(lobbyQueue).to(lobbyTopicExchange).with("battleships.*");
//    }


//    @Bean
//    TopicExchange achievementsEventsTopicExchange() {
//        return new TopicExchange(ACHIEVEMENTS_EXCHANGE);
//    }
//    @Bean
//    Queue achievementsEventsQueue() {
//        return new Queue(ACHIEVEMENTS_QUEUE);
//    }
//
//    @Bean
//    Binding bindAchievementsQueueToTopic(TopicExchange achievementsEventsTopicExchange, Queue achievementsEventsQueue) {
//        return BindingBuilder.bind(achievementsEventsQueue).to(achievementsEventsTopicExchange).with("achievements.*");
//    }


}
