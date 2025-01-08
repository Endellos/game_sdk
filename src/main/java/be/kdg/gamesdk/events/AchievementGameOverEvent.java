package be.kdg.gamesdk.events;

import java.util.UUID;

/**
 * Event representing the completion of a game and the user’s performance for achievement purposes.
 * <p>
 * This event is used to send information about a game’s completion, including the user’s performance data in JSON format.
 * </p>
 *
 * @param gameName       The name of the game.
 * @param playerId         The unique identifier of the user whose performance is being recorded.
 * @param sessionId      The unique identifier of the session during which the game was played.
 * @param userPerformance The JSON string representing the user’s performance data (customized per game).
 */
public record AchievementGameOverEvent(
        String gameName,
        UUID playerId,
        UUID sessionId,
        UserPerformance userPerformance
) {}
