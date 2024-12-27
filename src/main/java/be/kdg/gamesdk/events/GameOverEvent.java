package be.kdg.gamesdk.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameOverEvent(
        UUID gameSessionId,
        UUID winnerId,
        UUID loserId,
        List<?> winnerMoves,
        List<?> loserMoves,
        LocalDateTime startTime,
        LocalDateTime endTime
) {}
