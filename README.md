# Bandit Games SDK



## Purpose
The purpose of this project is to provide a library that game developers can use to create games for the Bandit Games platform. The library provides a set of APIs that game developers can use to interact with the Bandit Games platform.

## Features
The Bandit Games SDK provides the following features:

- **AMQP Messaging** - Facilitates communication with the Bandit Games messaging service.
- **All external communication** - The SDK handles all external communication with the Bandit Games platform. Letting you focus on building an amazing game.
- **Security** - The SDK partially handles security and SSO for you.  

## Getting Started
### Building the Bandit Games SDK

1. **Clone the Repository**  
   Clone this repository to your local machine.

2. **Build the Project**  
   Use one of the following commands to build the project:

   ```bash
   ./gradlew clean build
   ```
   or
   ```bash
   gradlew jar
   ```

   This will generate a JAR file in the `build/libs` directory. The generated JAR file is the Bandit Games SDK that you can use in your project.
   Copy the generated JAR file to your project.
3. **Add the SDK to Your Project**  

   Add the Bandit Games SDK to your project by including the following dependency in your `build.gradle` file:

   ```groovy
   implementation files('gameSDK-0.0.1-SNAPSHOT.jar')
   ```


## Usage
### Setup
Add the name of the game to the `application.properties` file. This file should be located in the `resources` directory of your project.
It is important to note that the name of the game should be unique and spelled exactly the same way as when you register it in
the BanditGames website.

```
game.name=MyGameName
```



### Incoming Messages
The Lobby sends a message when it matches 2 players to play a game. This needs to be handled by StartGameSessionUseCase.
You need to write your own implementation of the StartGameSessionUseCase.


```java
@Service
public class MyGameStartGameSessionUseCase implements StartGameSessionUseCase {

 @Override
 public void startGameSession(StartGameSessionCommand command) {
  // Your custom game logic for starting the session
  // Example: Initialize game state, players, board, etc.
  System.out.println("Starting game with players: " + command.player1().username() + " and " + command.player2().username());
 }
}
```

### Outgoing Messages
After the game is over, you need to send the game result to the BanditGames platform.


1. Analytics 
 You need to send the game result to the BanditGames analytics service. In order to do this use the `AnalyticsPublisher` class.
 
```java 
@Component
public class AnalyticsAdapter implements AnalyticsPort {
    private final AnalyticsPublisher analyticsPublisher;

    public AnalyticsAdapter(AnalyticsPublisher analyticsPublisher) {
        this.analyticsPublisher = analyticsPublisher;
    }

    @Override
    public void publishAnalytics(GameOverEvent gameOverEvent) {
        analyticsPublisher.publishAnalyticsEvent(gameOverEvent);
    }
}
```

2. Achievements 
You are free to write your own achievements. To allow that submit your achievements when registering your game on the 
platform.
Example of an achievement:

```json
{
  "id": "7d29cd1b-23ac-41cb-8ca2-ce43b509c287",
  "game_id": "1a2b3c4d-5678-90ab-cdef-1234567890ab",
  "game_name": "BattleShip",
  "name": "First Victory",
  "description": "Win your first game of Battleship.",
  "criteria": {
    "criteria": [
      {
        "key": "win",
        "operator": "==",
        "value": true
      },
      {
        "key": "misses",
        "operator": "<=",
        "value": 0
      },
      {
        "key": "hits",
        "operator": ">=",
        "value": 1
      },
      {
        "key": "duration",
        "operator": "<=",
        "value": 300
      }
    ]
  },
  "reward_points": 10
}
```
In your game you should provide all necessary info to be able to trigger the achievement. You need to have a class
implementing `UserPerformance` interface.

```java
      public class MyGameUserPerformance implements UserPerformance {
            private int hits;
            private int misses;
            private int duration;
            private boolean win;
        
            public MyGameUserPerformance(int hits, int misses, int duration, boolean win) {
                this.hits = hits;
                this.misses = misses;
                this.duration = duration;
                this.win = win;
            }
        
            @Override
            public Map<String, Object> getPerformance() {
                Map<String, Object> performance = new HashMap<>();
                performance.put("hits", hits);
                performance.put("misses", misses);
                performance.put("duration", duration);
                performance.put("win", win);
                return performance;
            }
        }
```
After that you can use the `AchievementsPublisher` class to publish the achievement.

```java
@Component
public class AchievementAdapter implements AchievementPort {

    private final AchievementsPublisher achievementsPublisher;

    public AchievementPortAdapter(AchievementsPublisher achievementsPublisher) {
        this.achievementsPublisher = achievementsPublisher;
    }

    @Override
    public void handleAchievementEvent(AchievementGameOverEvent eventWinner, AchievementGameOverEvent eventLoser) {
        achievementsPublisher.publishAchievementsEvent(eventWinner, eventLoser);
    }
}
```
### Registering the Game
After your game is ready, you need to register it on the BanditGames platform. Very important is to provide the name of the game exactly as it is in the `application.properties` file.

- **Achievements**: You need to provide the achievements that you have implemented in your game. Input them in the text area in a json format.
#### Example:
```
{
  "achievements": [
  {
  "gameName": "Click Fast",
  "name": "10 clicks",
  "description": "Click more than 10 times.",
  "criteria": [
  {
  "key": "score",
  "operator": ">=",
  "value": 10
  }
  ]
  }
  ]
  }
```
