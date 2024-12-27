package be.kdg.gamesdk.commands;

import be.kdg.gamesdk.dtos.PlayerDTO;

public record StartGameSessionCommand(PlayerDTO player1, PlayerDTO player2) {

}
