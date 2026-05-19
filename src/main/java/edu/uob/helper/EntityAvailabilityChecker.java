package edu.uob.helper;

import edu.uob.Actions.GameAction;
import edu.uob.Entities.Artefact;
import edu.uob.Entities.GameEntity;
import edu.uob.Entities.Player;
import edu.uob.GameWorld;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class EntityAvailabilityChecker {

    private EntityAvailabilityChecker() {
    }

    public static boolean isInOtherPlayersInv(GameEntity entity, Player currentPlayer, Collection<Player> allPlayers) {
        if (!(entity instanceof Artefact)) {
            return false;
        }
        for (Player player : allPlayers) {
            if (player.equals(currentPlayer)) {
                continue;
            }
            if (player.getInventory().contains(entity)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> findEntityNamesInAction(GameAction action) {
        Set<String> entityNames = new HashSet<>();
        entityNames.addAll(action.getConsumed());
        entityNames.addAll(action.getProduced());
        entityNames.addAll(action.getSubjects());
        return entityNames;
    }

    public static Set<String> findEntitiesInOtherPlayersInv(GameAction action, Player currentPlayer,
                                                            GameWorld gameWorld, Collection<Player> allPlayers) {
        Set<String> entityNames = findEntityNamesInAction(action);
        Set<String> entitiesInOtherPlayersInventory = new HashSet<>();

        for (String entityName : entityNames) {
            if (entityName == null || entityName.trim().equalsIgnoreCase("health")) {
                continue;
            }

            GameEntity entity = gameWorld.getEntity(entityName);
            if (entity == null) {
                continue;
            }

            if (isInOtherPlayersInv(entity, currentPlayer, allPlayers)) {
                entitiesInOtherPlayersInventory.add(entityName);
            }
        }
        return entitiesInOtherPlayersInventory;
    }

    public static boolean areEntitiesNotInOtherPlayerInv(GameAction action, Player currentPlayer,
                                                         GameWorld gameWorld, Collection<Player> allPlayers) {
        Set<String> outOfBoundEntities = findEntitiesInOtherPlayersInv(action, currentPlayer, gameWorld, allPlayers);
        return outOfBoundEntities.isEmpty();
    }
}