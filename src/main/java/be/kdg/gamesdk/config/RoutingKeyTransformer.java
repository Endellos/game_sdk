package be.kdg.gamesdk.config;

import java.util.regex.Pattern;

public class RoutingKeyTransformer {
    private static final Pattern INVALID_CHARACTERS = Pattern.compile("[^a-zA-Z0-9_-]");
    public static String transformGameNameToQueueName(String gameName) {
        // Replace spaces with underscores
        String transformedName = gameName.replaceAll("\\s+", "_");

        // Remove any characters that are not alphanumeric, underscores, or hyphens
        transformedName = INVALID_CHARACTERS.matcher(transformedName).replaceAll("");

        // Ensure the name does not exceed the maximum allowed length for RabbitMQ queue names
        final int MAX_LENGTH = 255;
        if (transformedName.length() > MAX_LENGTH) {
            transformedName = transformedName.substring(0, MAX_LENGTH);
        }

        return transformedName;
    }
}
