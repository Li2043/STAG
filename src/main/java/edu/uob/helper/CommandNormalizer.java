package edu.uob.helper;

public final class CommandNormalizer {
    private CommandNormalizer() {
    }

    public static String normalizeCommand(String command) {
        return command.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static String[] tokenizeCommand(String command) {
        String normalizedCommand = normalizeCommand(command);
        if (normalizedCommand.isEmpty()) {
            return new String[0];
        }
        return normalizedCommand.split("\\s+");
    }
}