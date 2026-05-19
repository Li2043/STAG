package edu.uob.Actions;

import edu.uob.Entities.*;
import edu.uob.GameWorld;
import edu.uob.helper.CommandNormalizer;
import edu.uob.helper.CommandValidator;
import edu.uob.helper.EntityAvailabilityChecker;

import java.util.*;

public class ActionMatcher {
    public enum MatchingState {
        NONE, MATCH, AMBIGUOUS
    }
    private MatchingState matchingState;

    public GameAction findMatchedAction(String command, GameWorld gameWorld,
                                        List<GameAction> gameActions, Player player,
                                        Collection<Player> allPlayers){
        List<GameAction> matchedActions = findMatchingActions(command, gameWorld, gameActions, player, allPlayers);
        int count = matchedActions.size();
        if (count == 0){
            this.matchingState  =  MatchingState.NONE;
            return null;
        }
        else if (count == 1){
            this.matchingState  =  MatchingState.MATCH;
            return matchedActions.get(0);
        }
        this.matchingState  =  MatchingState.AMBIGUOUS;
        return null;
    }

    public MatchingState getMatchingState() {
        return matchingState;
    }

    private List<GameAction> findMatchingActions(String command, GameWorld gameWorld, List<GameAction> gameActions,
                                               Player player, Collection<Player> allPlayers) {
        String normalizedCommand = CommandNormalizer.normalizeCommand(command);
        String[] tokens = CommandNormalizer.tokenizeCommand(normalizedCommand);
        List<GameAction> matchingActions = new ArrayList<>();
        for  (GameAction gameAction : gameActions) {
            if (matchAction(normalizedCommand, tokens, gameAction, player, gameWorld, allPlayers)){
                matchingActions.add(gameAction);
            }
        }
        return matchingActions;
    }

    private boolean matchAction(String normalizedCommand, String[] tokens, GameAction gameAction,
                                  Player player, GameWorld gameWorld, Collection<Player> allPlayers){
        //if match trigger
        if (!hasMatchingTrigger(normalizedCommand, gameAction)){
            return false;
        }
        //get subject
        Set<GameEntity> subjectsInCommand = findSubjectsInCommand(tokens, gameAction, gameWorld);
        Set<GameEntity> subjectsOfAction = findActionSubjects(gameAction, gameWorld);

        if (CommandValidator.checkExtraneousEntity(tokens, gameWorld, subjectsOfAction)) {
            return false;
        }
        if (subjectsInCommand.isEmpty()) {
            return false;
        }
        //check subject exists?
        if (subjectsOfAction.isEmpty()){
            return false;
        }
        //check subject availability
        if (!areAllSubjectsAvailable(gameAction, player, gameWorld)){
            return false;
        }
        return EntityAvailabilityChecker.areEntitiesNotInOtherPlayerInv(gameAction, player,
                gameWorld, allPlayers);
    }

    private Set<GameEntity> findActionSubjects(GameAction gameAction, GameWorld gameWorld) {
        Set<GameEntity> subjects = new HashSet<>();
        Set<String> subjectsOfAction = gameAction.getSubjects();
        for (String subjectName : subjectsOfAction) {
            GameEntity subject = gameWorld.getEntity(subjectName);
            if (subject != null) {
                subjects.add(subject);
            }
        }
        return subjects;
    }

    //check if a word is in trigger list
    private boolean hasMatchingTrigger (String command, GameAction gameAction){
        Set<String> triggerSet = gameAction.getTriggers();
        for(String trigger : triggerSet){
            String normalizedTrigger = CommandNormalizer.normalizeCommand(trigger);
            String triggerWithSpace = " " +  normalizedTrigger + " ";
            String commandWithSpace = " " +  command + " ";
            if (commandWithSpace.contains(triggerWithSpace)){
                return true;
            }
        }
        return false;
    }

    private Set<GameEntity> extractEntities(String[] tokens, GameWorld gameWorld){
        Set<GameEntity> entities = new HashSet<>();
        for (String token : tokens) {
            if (gameWorld.hasEntity(token)){
                entities.add(gameWorld.getEntity(token));
            }
        }
        return entities;
    }

    private Set<GameEntity> findSubjectsInCommand(String[] tokens, GameAction gameAction, GameWorld gameWorld){
        Set<GameEntity> entitiesInCommand = extractEntities(tokens, gameWorld);
        Set<String> subjectNames = gameAction.getSubjects();
        Set<GameEntity> subjectsInCommand = new HashSet<>();

        for (GameEntity entity : entitiesInCommand) {
            if (entity != null && subjectNames.contains(entity.getName().toLowerCase())) {
                subjectsInCommand.add(entity);
            }
        }
        return subjectsInCommand;
    }

    private boolean isSubjectAvailable (GameEntity subjectEntity, Player player, GameWorld gameWorld){
        if (subjectEntity == null || player == null || gameWorld == null){
            return false;
        }
        Location currentLocation = player.getCurrentLocation();
        if (currentLocation == null){
            return false;
        }
        Set<Artefact> currentLocationArtefacts = currentLocation.getArtefacts();
        Set<Artefact> inventory = player.getInventory();
        Set<edu.uob.Entities.Character> currentLocationCharacters = currentLocation.getCharacters();
        Set<Location> paths = currentLocation.getPaths();
        Set<Furniture> currentLocationFurniture = currentLocation.getFurniture();

        if  (currentLocationCharacters.contains(subjectEntity) ||
                currentLocationArtefacts.contains(subjectEntity)||
                inventory.contains(subjectEntity) ||
                currentLocationFurniture.contains(subjectEntity)){
            return true;
        }
        if (subjectEntity instanceof Location) {
            return currentLocation.equals(subjectEntity) || paths.contains(subjectEntity);
        }
        return false;
    }

    private boolean areAllSubjectsAvailable(GameAction gameAction, Player player, GameWorld gameWorld){
        Set<String> subjectNames= gameAction.getSubjects();
        for (String subjectName : subjectNames) {
            GameEntity subjectEntity = gameWorld.getEntity(subjectName);
            if (!isSubjectAvailable(subjectEntity, player, gameWorld)) {
                return false;
            }
        }
        return true;
    }
}

