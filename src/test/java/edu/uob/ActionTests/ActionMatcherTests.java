package edu.uob.ActionTests;

import edu.uob.Actions.ActionMatcher;
import edu.uob.Actions.GameAction;
import edu.uob.Entities.Artefact;
import edu.uob.Entities.Location;
import edu.uob.Entities.Player;
import edu.uob.GameWorld;
import edu.uob.LoaderParser.ActionLoader;
import edu.uob.LoaderParser.EntityLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ActionMatcherTests {

    private GameWorld world;
    private List<GameAction> basicActions;
    private ActionMatcher matcher;

    private Player simon;
    private Player lily;

    private Location cabin;
    private Location forest;
    private Artefact key;

    @BeforeEach
    public void setup() {
        EntityLoader entityLoader = new EntityLoader();
        ActionLoader actionLoader = new ActionLoader();

        world = entityLoader.loadEntity(new File("config" + File.separator + "basic-entities.dot"));
        basicActions = actionLoader.loadActions(new File("config" + File.separator + "basic-actions.xml"));

        matcher = new ActionMatcher();

        cabin = world.getLocation("cabin");
        forest = world.getLocation("forest");
        key = (Artefact) world.getEntity("key");

        simon = new Player("Simon", "player", cabin);
        lily = new Player("Lily", "player", cabin);
        cabin.addCharacter(simon);
        cabin.addCharacter(lily);
    }

    @Test
    public void testUnlockMatch() {
        forest.removeArtefact(key);
        simon.addArtefact(key);
        GameAction result = matcher.findMatchedAction("unlock trapdoor", world,
                basicActions, simon, List.of(simon, lily)
        );
        assertNotNull(result, "should match unlock action");
        assertEquals(ActionMatcher.MatchingState.MATCH, matcher.getMatchingState(), "state should be match");
        assertTrue(result.getTriggers().contains("unlock"), "wrong action matched");
    }

    @Test
    public void testUnlockNoSubject() {
        forest.removeArtefact(key);
        simon.addArtefact(key);
        GameAction result = matcher.findMatchedAction("unlock", world, basicActions,
                simon, List.of(simon, lily)
        );
        assertNull(result, "command with no subject should not match");
        assertEquals(ActionMatcher.MatchingState.NONE, matcher.getMatchingState(), "state should be none");
    }

    @Test
    public void testOtherPlayerHasKeyNoMatch() {
        forest.removeArtefact(key);
        lily.addArtefact(key);
        GameAction result = matcher.findMatchedAction("unlock trapdoor", world,
                basicActions, simon, List.of(simon, lily));
        assertNull(result, "should not match when other player has key");
        assertEquals(ActionMatcher.MatchingState.NONE, matcher.getMatchingState(), "state should be none");
    }

    @Test
    public void testExtraneousEntityNoMatch() {
        forest.removeArtefact(key);
        simon.addArtefact(key);

        GameAction result = matcher.findMatchedAction("unlock trapdoor with key potion",
                world, basicActions, simon, List.of(simon, lily)
        );
        assertNull(result, "extraneous entity should stop match");
        assertEquals(ActionMatcher.MatchingState.NONE, matcher.getMatchingState(), "state should be none");
    }

    @Test
    public void testAmbiguousMatch() {
        List<GameAction> actions = new ArrayList<>();
        GameAction first = new GameAction(Set.of("break"), Set.of("axe", "potion"),
                Set.of("potion"), Set.of("key"), "first"
        );

        GameAction second = new GameAction(Set.of("break"),
                Set.of("axe", "trapdoor"), Set.of("trapdoor"), Set.of(), "second"
        );
        actions.add(first);
        actions.add(second);

        GameAction result = matcher.findMatchedAction("break with axe", world, actions,
                simon, List.of(simon, lily));
        assertNull(result, "ambiguous command should not return one action");
        assertEquals(ActionMatcher.MatchingState.AMBIGUOUS, matcher.getMatchingState(), "state should be ambiguous");
    }
}
