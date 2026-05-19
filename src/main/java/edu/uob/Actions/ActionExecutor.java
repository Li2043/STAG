package edu.uob.Actions;

import edu.uob.Entities.*;
import edu.uob.Entities.Character;
import edu.uob.GameWorld;
import edu.uob.helper.EntityAvailabilityChecker;

import java.util.Collection;
import java.util.Set;

public class ActionExecutor {

    public String executeAction (GameAction action, Player player, GameWorld gameWorld, Collection<Player> allPlayers){
        Set<String> entitiesInOtherPlayersInventory = EntityAvailabilityChecker.findEntitiesInOtherPlayersInv(action, player,
                gameWorld, allPlayers);
        if  (!entitiesInOtherPlayersInventory.isEmpty()) {
            return "ERROR: " + entitiesInOtherPlayersInventory + " is in other players' inv";
        }
        executeConsumed(action, player, gameWorld, allPlayers);
        executeProduced(action, player, gameWorld,  allPlayers);
        return action.getNarration();
    }

    private void executeConsumed(GameAction action, Player player, GameWorld gameWorld, Collection<Player> allPlayers){
        Set<String> consumedEntityNames = action.getConsumed();
        Location storeroom = getStoreroom(gameWorld);
        for (String consumedName : consumedEntityNames) {
            if (consumedName.trim().equalsIgnoreCase("health")) {
                if (!consumeHealth(player)){
                    handlePlayerDeath(player, gameWorld);
                }
                continue;
            }
            GameEntity entity = gameWorld.getEntity(consumedName);
            if (entity == null) {continue;}
            if (EntityAvailabilityChecker.isInOtherPlayersInv(entity, player, allPlayers)) {
                continue;
            }
            if (entity instanceof Location) {
                removePathToConsumedLocation((Location)entity, player);
                continue;
            }

            if (removeNonLocationEntityFromWorld(entity, player, gameWorld)) {
                placeNonLocationEntity(entity, storeroom);
            }
        }
    }


    private void executeProduced(GameAction action, Player player, GameWorld gameWorld, Collection<Player> allPlayers){
        Set<String> producedEntityNames = action.getProduced();
        Location currentLocation = player.getCurrentLocation();
        for (String producedName : producedEntityNames) {
            if (producedName.trim().equalsIgnoreCase("health")) {
                produceHealth(player);
                continue;
            }
            GameEntity entity = gameWorld.getEntity(producedName);
            if (entity == null) {continue;}
            if (EntityAvailabilityChecker.isInOtherPlayersInv(entity, player, allPlayers)) {
                continue;
            }
            if (entity instanceof Location) {
                addPathToProducedLocation((Location) entity, player);
                continue;
            }
            if (removeNonLocationEntityFromWorld(entity, player, gameWorld)) {
                placeNonLocationEntity(entity, currentLocation);
            }
        }
    }


    private boolean removeNonLocationEntityFromWorld (GameEntity entity, Player player, GameWorld gameWorld){
        if (entity == null || player == null || gameWorld == null) {
            return false;
        }
        if (entity instanceof Artefact){
            return removeArtefactFromWorld((Artefact)entity, player, gameWorld);
        }
        if (entity instanceof Furniture){
            return removeFurnitureFromWorld((Furniture)entity, gameWorld);
        }
        if (entity instanceof Character) {
            return removeCharacterFromWorld((Character)entity, gameWorld);
        }
        return false;
    }

    private boolean removeArtefactFromWorld(Artefact artefact, Player player, GameWorld gameWorld){
        if (player.getInventory().contains(artefact)){
            return player.removeArtefact(artefact);
        }
        for (Location location : gameWorld.getLocations()) {
            if (location.getArtefacts().contains(artefact)) {
                return location.removeArtefact(artefact);
            }
        }
        return false;
    }

    private boolean removeFurnitureFromWorld (Furniture furniture, GameWorld gameWorld){
        for (Location location : gameWorld.getLocations()) {
            if (location.getFurniture().contains(furniture)) {
                return location.removeFurniture(furniture);
            }
        }
        return false;
    }

    private boolean removeCharacterFromWorld (Character character, GameWorld gameWorld){
        for (Location location : gameWorld.getLocations()) {
            if (location.getCharacters().contains(character)) {
                location.removeCharacter(character);
                return true;
            }
        }
        return false;
    }


    private boolean removePathToConsumedLocation(Location destinationLocation, Player player){
        if  (player == null) {
            return false;
        }
        Location currentLocation = player.getCurrentLocation();
        if (currentLocation == null) {
            return false;
        }
        Set<Location> availableDestinations = currentLocation.getPaths();
        if (availableDestinations == null) {
            return false;
        }
        if (availableDestinations.contains(destinationLocation)) {
            return currentLocation.removePath(destinationLocation);
        }
        return false;
    }




    private boolean addPathToProducedLocation(Location producedLocation, Player player){
        if (player == null || producedLocation == null) {
            return false;
        }
        Location currentLocation = player.getCurrentLocation();
        if (currentLocation == null) {
            return false;
        }
        Set<Location> currentPaths = currentLocation.getPaths();
        if (currentPaths == null) {
            return false;
        }
        return currentLocation.addPath(producedLocation);
    }

    private boolean placeNonLocationEntity(GameEntity entity, Location location){
        if (entity == null || location == null) {
            return false;
        }
        if (entity instanceof Artefact){
            Artefact artefact = (Artefact) entity;
            location.addArtefact(artefact);
            return true;
        }
        if (entity instanceof Furniture){
            Furniture furniture = (Furniture) entity;
            location.addFurniture(furniture);
            return true;
        }
        if (entity instanceof edu.uob.Entities.Character) {
            edu.uob.Entities.Character  gameCharacter = (edu.uob.Entities.Character) entity;
            location.addCharacter(gameCharacter);
            return true;
        }
        return false;
    }



    private Location getStoreroom(GameWorld gameWorld){
        return gameWorld.getLocation("storeroom");
    }

    private void produceHealth(Player player){
        if (player == null){
            return;
        }
        player.addHealth();
    }

    //if player die after lose health, return false
    private boolean consumeHealth(Player player){
        if (player == null){return false;}
        return player.loseHealth();
    }

    private boolean handlePlayerDeath(Player player, GameWorld gameWorld){
        if (player == null || gameWorld == null){return false;}
        Location deathLocation = player.getCurrentLocation();
        player.moveToStartLocation();
        player.resetHealth();
        player.dropInventoryToLocation(deathLocation);
        return true;
    }
}

