package edu.uob.ActionTests;

import edu.uob.Actions.ActionExecutor;
import edu.uob.Actions.GameAction;
import edu.uob.Entities.Artefact;
import edu.uob.Entities.Location;
import edu.uob.Entities.Player;
import edu.uob.GameWorld;
import edu.uob.LoaderParser.EntityLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ActionExecutorTests {

    private GameWorld world;
    private ActionExecutor executor;
    private Player simon;
    private Player lily;
    private Location cabin;
    private Location forest;
    private Location cellar;
    private Artefact key;

    @BeforeEach
    public void setup() {
        EntityLoader loader = new EntityLoader();
        world = loader.loadEntity(new File("config" + File.separator + "basic-entities.dot"));
        executor = new ActionExecutor();
        cabin = world.getLocation("cabin");
        forest = world.getLocation("forest");
        cellar = world.getLocation("cellar");
        key = (Artefact) world.getEntity("key");
        simon = new Player("Simon", "player", cabin);
        lily = new Player("Lily", "player", cabin);
        cabin.addCharacter(simon);
        cabin.addCharacter(lily);
    }

    @Test
    public void testUnlockActionSuccess() {
        // put key into Simon inventory
        forest.removeArtefact(key);
        simon.addArtefact(key);
        GameAction unlock = new GameAction(Set.of("unlock"), Set.of("trapdoor", "key"),
                Set.of("key"), Set.of("cellar"), "unlock narration");
        String result = executor.executeAction(unlock, simon, world, List.of(simon, lily));
        assertEquals("unlock narration", result, "narration wrong");
        assertFalse(simon.getInventory().contains(key), "key should be consumed");
        assertTrue(cabin.getPaths().contains(cellar), "cellar should be added");
    }

    @Test
    public void testUnlockActionFailWhenOtherPlayerHasKey() {
        // put key into Lily inventory
        forest.removeArtefact(key);
        lily.addArtefact(key);
        GameAction unlock = new GameAction(Set.of("unlock"), Set.of("trapdoor", "key"),
                Set.of("key"), Set.of("cellar"), "unlock narration");
        String result = executor.executeAction(unlock, simon, world, List.of(simon, lily));
        assertTrue(result.toLowerCase().contains("error"), "should return error");
        assertFalse(cabin.getPaths().contains(cellar), "cellar should not be added");
        assertTrue(lily.getInventory().contains(key), "lily should still have key");
    }

}