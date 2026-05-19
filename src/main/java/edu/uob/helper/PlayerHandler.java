package edu.uob.helper;

import edu.uob.GameWorld;

import edu.uob.Entities.Location;
import edu.uob.Entities.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;


public class PlayerHandler {

    private final GameWorld gameWorld;
    private final Map<String, Player> players;

    public PlayerHandler(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.players = new HashMap<>();
    }

    public Player findOrCreatePlayer (String playerName) {
        Player player = players.get(playerName);
        if (player == null) {
            Location startLocation = gameWorld.getStartLocation();
            player = new Player(playerName, "New player", startLocation);
            players.put(playerName, player);
        }
        return player;
    }


    public Collection<Player> getAllPlayers() {
        return players.values();
    }
}