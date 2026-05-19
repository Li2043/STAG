package edu.uob.LoaderParser;


import edu.uob.Entities.Artefact;
import edu.uob.Entities.GameEntity;
import edu.uob.Entities.Location;
import edu.uob.Entities.Player;
import edu.uob.GameWorld;
import edu.uob.helper.CommandValidator;
import edu.uob.helper.PlayerHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class BuiltInCommandHandler {

    private enum BuiltInCommand {
        LOOK,
        GET,
        DROP,
        GOTO,
        INVENTORY,
        HEALTH
    }

    private static final Map<String, BuiltInCommand> BUILT_IN_COMMANDS = createBuiltInCommandMap();
    private final GameWorld gameWorld;
    private final PlayerHandler playerHandler;
    private final DescriptionFormatter descriptionFormatter;

    public BuiltInCommandHandler(GameWorld gameWorld, PlayerHandler playerHandler) {
        this.gameWorld = gameWorld;
        this.playerHandler = playerHandler;
        this.descriptionFormatter = new DescriptionFormatter();
    }

    public String handleBuiltInCommand(Player player, String command) {
        if (countBuiltInCommands(command) > 1) {
            return "Composite command not supported";
        }

        BuiltInCommand builtInCommand = findBuiltInCommand(command);
        if (builtInCommand == null) {
            return null;
        }

        switch (builtInCommand) {
            case LOOK:
                return executeLook(player, command);
            case INVENTORY:
                return executeInventory(player, command);
            case GET:
                return executeGet(player, command);
            case DROP:
                return executeDrop(player, command);
            case GOTO:
                return executeGoto(player, command);
            case HEALTH:
                return executeHealth(player, command);
            default:
                return null;
        }
    }

    private static Map<String, BuiltInCommand> createBuiltInCommandMap() {
        Map<String, BuiltInCommand> commands = new HashMap<>();
        commands.put("look", BuiltInCommand.LOOK);
        commands.put("get", BuiltInCommand.GET);
        commands.put("drop", BuiltInCommand.DROP);
        commands.put("goto", BuiltInCommand.GOTO);
        commands.put("inv", BuiltInCommand.INVENTORY);
        commands.put("inventory", BuiltInCommand.INVENTORY);
        commands.put("health", BuiltInCommand.HEALTH);
        return Collections.unmodifiableMap(commands);
    }

    private int countBuiltInCommands(String command) {
        int count = 0;
        String[] tokens = command.split("\\s+");

        for (String token : tokens) {
            if (BUILT_IN_COMMANDS.containsKey(token)) {
                count++;
            }
        }

        return count;
    }

    private BuiltInCommand findBuiltInCommand(String command) {
        BuiltInCommand matchedCommand = null;
        String[] tokens = command.split("\\s+");

        for (String token : tokens) {
            BuiltInCommand currentCommand = BUILT_IN_COMMANDS.get(token);
            if (currentCommand == null) {
                continue;
            }

            if (matchedCommand == null) {
                matchedCommand = currentCommand;
            } else if (currentCommand != matchedCommand) {
                return null;
            }
        }

        return matchedCommand;
    }

    private String executeLook(Player player, String command) {
        String[] tokens = command.split("\\s+");
        if (!extractMentionedEntities(tokens).isEmpty()) {
            return "ERROR: Extraneous entity";
        }

        return descriptionFormatter.formatDescription(
                player.getCurrentLocation(),
                player,
                playerHandler.getAllPlayers()
        );
    }

    private String executeInventory(Player player, String command) {
        String[] tokens = command.split("\\s+");
        if (!extractMentionedEntities(tokens).isEmpty()) {
            return "ERROR: Extraneous entity";
        }

        Set<Artefact> inventory = player.getInventory();
        if (inventory.isEmpty()) {
            return "Inventory is empty";
        }

        StringBuilder result = new StringBuilder();
        result.append("Inventory: \n");

        for (Artefact artefact : inventory) {
            result.append(artefact.getName()).append("\n");
        }

        return result.toString();
    }

    private String executeGet(Player player, String command) {
        Location currentLocation = player.getCurrentLocation();
        Set<Artefact> availableArtefacts = currentLocation.getArtefacts();
        return executeSingleArtefactMove(BuiltInCommand.GET, command, player, availableArtefacts);
    }

    private String executeDrop(Player player, String command) {
        Set<Artefact> inventoryArtefacts = player.getInventory();
        return executeSingleArtefactMove(BuiltInCommand.DROP, command, player, inventoryArtefacts);
    }

    private String executeSingleArtefactMove(BuiltInCommand builtInCommand, String command,
                                             Player player, Set<Artefact> artefacts) {
        String[] tokens = command.split("\\s+");
        Location currentLocation = player.getCurrentLocation();
        int mentionedEntityCount = extractMentionedEntities(tokens).size();

        if (CommandValidator.checkExtraneousEntity(tokens, gameWorld, artefacts)) {
            if (mentionedEntityCount > 1) {
                return "ERROR: Extraneous entity";
            }
            return "Not found";
        }

        List<Artefact> matchingArtefacts = findMatchingArtefacts(artefacts, tokens);
        if (matchingArtefacts.size() > 1) {
            return "Only one artefact can be accepted";
        }
        if (matchingArtefacts.isEmpty()) {
            return "Not found";
        }

        Artefact artefact = matchingArtefacts.get(0);

        if (builtInCommand == BuiltInCommand.GET) {
            currentLocation.removeArtefact(artefact);
            player.addArtefact(artefact);
            return "Got " + artefact.getName() + " successfully";
        }

        if (builtInCommand == BuiltInCommand.DROP) {
            player.removeArtefact(artefact);
            currentLocation.addArtefact(artefact);
            return "Dropped " + artefact.getName() + " successfully";
        }

        throw new IllegalArgumentException("executeSingleArtefactMove only supports GET and DROP");
    }

    private List<Artefact> findMatchingArtefacts(Set<Artefact> artefacts, String[] tokens) {
        Set<String> tokenSet = new HashSet<>();
        for (String token : tokens) {
            tokenSet.add(token.toLowerCase());
        }

        List<Artefact> matchingArtefacts = new ArrayList<>();
        for (Artefact artefact : artefacts) {
            String artefactName = artefact.getName().toLowerCase();
            if (tokenSet.contains(artefactName)) {
                matchingArtefacts.add(artefact);
            }
        }

        return matchingArtefacts;
    }

    private String executeGoto(Player player, String command) {
        String[] tokens = command.split("\\s+");
        Location currentLocation = player.getCurrentLocation();
        Set<Location> paths = currentLocation.getPaths();

        int entityCount = extractMentionedEntities(tokens).size();
        if (CommandValidator.checkExtraneousEntity(tokens, gameWorld, paths)) {
            if (entityCount > 1) {
                return "ERROR: Extraneous entity";
            }
            return "Not found";
        }

        Location matchingLocation = null;
        Set<Location> matchedDestinations = new HashSet<>();

        for (String token : tokens) {
            for (Location path : paths) {
                if (token.equals(path.getName().toLowerCase())) {
                    matchingLocation = path;
                    matchedDestinations.add(path);
                }
            }
        }

        if (matchedDestinations.size() > 1) {
            return "Only one destination can be accepted";
        }

        if (matchedDestinations.isEmpty()) {
            return "Not found";
        }

        boolean movedSuccessfully = player.movePlayer(matchingLocation);
        if (movedSuccessfully) {
            return "Moved to " + matchingLocation.getName() + " successfully";
        }

        return "Failed to move to " + matchingLocation.getName();
    }

    private String executeHealth(Player player, String command) {
        String[] tokens = command.split("\\s+");
        if (!extractMentionedEntities(tokens).isEmpty()) {
            return "ERROR: Extraneous entity";
        }

        return "Health: " + player.getHealth();
    }

    private Set<String> extractMentionedEntities(String[] tokens) {
        Set<String> mentionedEntities = new HashSet<>();

        for (String token : tokens) {
            String normalizedToken = token.trim().toLowerCase();
            if (normalizedToken.isEmpty()) {
                continue;
            }

            if (gameWorld.hasEntity(normalizedToken)) {
                mentionedEntities.add(normalizedToken);
            }
        }

        return mentionedEntities;
    }
}