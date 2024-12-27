package be.kdg.gamesdk.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnalysisGameOverEvent(UUID matchId, String game, UUID player1Id, UUID player2Id, LocalDateTime startTime,
                                    LocalDateTime endTime, int player1MoveCounts, int player2MoveCounts,
                                    UUID winnerId) {}
