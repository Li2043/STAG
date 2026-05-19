package edu.uob.LoaderParser;

import edu.uob.helper.CommandNormalizer;

public final class CommandParser {

    public ParsedCommand parseCommand(String command) {
        if (command == null) {
            return ParsedCommand.invalid("Error: command is null");
        }
        if (command.isBlank()) {
            return ParsedCommand.invalid("Invalid command: command is empty");
        }
        if (!command.contains(":")) {
            return ParsedCommand.invalid("Invalid command: No colon");
        }

        String[] parts = command.split(":", 2);
        String playerName = parts[0].trim();
        String rawActionCommand = parts[1].trim();

        if (playerName.isEmpty() && rawActionCommand.isEmpty()) {
            return ParsedCommand.invalid("Invalid command: No player and action name");
        }
        if (playerName.isEmpty()) {
            return ParsedCommand.invalid("Invalid command: No player name");
        }
        if (!isPlayerNameValid(playerName)) {
            return ParsedCommand.invalid("Invalid player name");
        }
        if (rawActionCommand.isEmpty()) {
            return ParsedCommand.invalid("Invalid command: No action name");
        }
        if (rawActionCommand.contains(":")) {
            return ParsedCommand.invalid("Invalid command: Too many colons");
        }

        String actionCommand = CommandNormalizer.normalizeCommand(rawActionCommand);
        if (actionCommand.isEmpty()) {
            return ParsedCommand.invalid("Invalid command: No action name");
        }

        return ParsedCommand.valid(playerName, actionCommand);
    }

    private boolean isPlayerNameValid(String playerName) {
        return playerName.matches("^[a-zA-Z\\s'-]+$");
    }

    public static final class ParsedCommand {
        private final boolean valid;
        private final String playerName;
        private final String actionCommand;
        private final String errorMessage;

        private ParsedCommand(boolean valid, String playerName, String actionCommand, String errorMessage) {
            this.valid = valid;
            this.playerName = playerName;
            this.actionCommand = actionCommand;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() {
            return valid;
        }

        public String getPlayerName() {
            return playerName;
        }

        public String getActionCommand() {
            return actionCommand;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        private static ParsedCommand valid(String playerName, String actionCommand) {
            return new ParsedCommand(true, playerName, actionCommand, null);
        }

        private static ParsedCommand invalid(String errorMessage) {
            return new ParsedCommand(false, null, null, errorMessage);
        }
    }
}