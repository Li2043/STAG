package edu.uob.LoaderParser;

import edu.uob.Actions.ActionExecutor;
import edu.uob.Actions.ActionMatcher;
import edu.uob.Actions.GameAction;
import edu.uob.Entities.Player;
import edu.uob.GameWorld;
import edu.uob.helper.PlayerHandler;

import java.util.List;

public final class CustomActionHandler {
    private final GameWorld gameWorld;
    private final List<GameAction> gameActions;
    private final PlayerHandler playerHandler;

    public CustomActionHandler(GameWorld gameWorld, List<GameAction> gameActions, PlayerHandler playerHandler) {
        this.gameWorld = gameWorld;
        this.gameActions = gameActions;
        this.playerHandler = playerHandler;
    }

    public String handleCustomAction(Player player, String actionCommand) {
        ActionMatcher actionMatcher = new ActionMatcher();
        GameAction matchedAction = actionMatcher.findMatchedAction(
                actionCommand,
                gameWorld,
                gameActions,
                player,
                playerHandler.getAllPlayers()
        );
        ActionMatcher.MatchingState state = actionMatcher.getMatchingState();

        if (state == ActionMatcher.MatchingState.NONE) {
            return "No action matched";
        }

        if (state == ActionMatcher.MatchingState.AMBIGUOUS) {
            return "Ambiguous action";
        }

        if (state == ActionMatcher.MatchingState.MATCH) {
            if (matchedAction == null) {
                return "Unknown command";
            }
            ActionExecutor executor = new ActionExecutor();
            return executor.executeAction(matchedAction, player, gameWorld, playerHandler.getAllPlayers());
        }

        return "Unknown command";
    }
}