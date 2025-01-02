package be.kdg.gamesdk.events;

/**
 * Marker interface for custom user performance objects.
 * <p>
 * This interface is used to allow games to define custom user performance objects for achievement events.
 * The user performance data should be in line with the achievement rules of the specific game.
 * </p>
 * <p>
 * Each game can implement this interface with its own specific fields, and the fields should be designed to capture
 * relevant performance data that will contribute to achievements.
 * </p>
 * <p>
 * Example usage:
 * <pre>
 * public class BattleshipUserPerformance implements UserPerformance {
 *     private final int hits;
 *     private final int misses;
 *
 *     public BattleshipUserPerformance(int hits, int misses) {
 *         this.hits = hits;
 *         this.misses = misses;
 *     }
 *

 * }
 * </pre>
 * </p>
 */
public interface UserPerformance {
}
