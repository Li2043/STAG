package edu.uob.ActionTests;

import edu.uob.Actions.GameAction;
import edu.uob.LoaderParser.ActionLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

//记得不要用下标，改成用trigger找action

public class ActionLoaderTests {
    ActionLoader basicActionLoader;
    List<GameAction> basicActions;

    ActionLoader extendActionLoader;
    List<GameAction> extendActions;

    File basicFile;
    File extendFile;

    private GameAction findActionByTrigger(List<GameAction> actions, String trigger) {
        for (GameAction action : actions) {
            if (action.getTriggers().contains(trigger)) {
                return action;
            }
        }
        return null;
    }

    @BeforeEach
    public void setup() {
        basicFile = new File("config" + File.separator + "basic-actions.xml");
        basicActionLoader = new ActionLoader();
        basicActions = basicActionLoader.loadActions(basicFile);

        extendFile = new File("config" + File.separator + "extended-actions.xml");
        extendActionLoader = new ActionLoader();
        extendActions = extendActionLoader.loadActions(extendFile);
    }

    @Test
    public void loadActionTest(){
        assertNotNull(basicActions, "Game Action list is null");
        assertFalse(basicActions.isEmpty(), "Game Action list should not be empty");
        assertEquals(2, basicActions.size(), "Basic Game Action list size should be 2");

        assertNotNull(extendActions, "Game Action list is null");
        assertFalse(extendActions.isEmpty(), "Game Action list should not be empty");
        assertEquals(8, extendActions.size(), "Extend Game Action list size should be 8");
    }

    @Test
    public void loadTriggerTest(){
        GameAction gameAction = findActionByTrigger(basicActions, "unlock");
        assertNotNull(gameAction, "Unlock action does not exist");
        assertTrue(gameAction.getTriggers().contains("open"), "Action trigger should contain open");
        assertTrue(gameAction.getTriggers().contains("unlock"), "Action trigger should contain unlock");

        GameAction gameAction2 = findActionByTrigger(basicActions, "chop");
        assertNotNull(gameAction2, "Chop action does not exist");
        assertTrue(gameAction2.getTriggers().contains("chop"), "Action trigger should contain chop");
        assertTrue(gameAction2.getTriggers().contains("cut"), "Action trigger should contain cut");
        assertTrue(gameAction2.getTriggers().contains("cutdown"), "Action trigger should contain cutdown");

        GameAction gameAction3 = findActionByTrigger(extendActions, "cut down");
        assertNotNull(gameAction3, "Cut down action does not exist");
        assertTrue(gameAction3.getTriggers().contains("cut down"), "Action trigger should contain cut down");
    }

    @Test
    public void loadSubjectsTest(){
        GameAction gameAction = findActionByTrigger(basicActions, "unlock");
        assertNotNull(gameAction, "Unlock action does not exist");
        assertTrue(gameAction.getSubjects().contains("trapdoor"), "Action subject should contain trapdoor");
        assertTrue(gameAction.getSubjects().contains("key"), "Action subject should contain key");

        GameAction gameAction2 = findActionByTrigger(basicActions, "chop");
        assertNotNull(gameAction2, "Chop action does not exist");
        assertTrue(gameAction2.getSubjects().contains("tree"), "Action subject should contain tree");
        assertTrue(gameAction2.getSubjects().contains("axe"), "Action subject should contain axe");
    }

    @Test
    public void loadConsumedTest(){
        GameAction gameAction = findActionByTrigger(basicActions, "unlock");
        assertNotNull(gameAction, "Unlock action does not exist");
        assertTrue(gameAction.getConsumed().contains("key"), "Action should consume key");

        GameAction gameAction2 = findActionByTrigger(basicActions, "chop");
        assertNotNull(gameAction2, "chop action does not exist");
        assertTrue(gameAction2.getConsumed().contains("tree"), "Action should consume tree");

        GameAction gameAction3 = findActionByTrigger(extendActions, "blow");
        assertNotNull(gameAction3, "blow action does not exist");
        assertTrue(gameAction3.getConsumed().isEmpty(), "Action consumed should be empty");
    }

    @Test
    public void loadProducedTest(){
        GameAction gameAction = findActionByTrigger(basicActions, "unlock");
        assertNotNull(gameAction, "Unlock action does not exist");
        assertTrue(gameAction.getProduced().contains("cellar"), "Action should produce cellar");

        GameAction gameAction2 = findActionByTrigger(basicActions, "chop");
        assertNotNull(gameAction2, "chop action does not exist");
        assertTrue(gameAction2.getProduced().contains("log"), "Action should produce log");

        GameAction gameAction3 = findActionByTrigger(extendActions, "fight");
        assertNotNull(gameAction3, "fight action does not exist");
        assertTrue(gameAction3.getProduced().isEmpty(), "Action produced should be empty");

        GameAction gameAction4 = findActionByTrigger(extendActions, "dig");
        assertNotNull(gameAction4, "dig action does not exist");
        assertTrue(gameAction4.getProduced().contains("hole"), "Action should produce hole");
        assertTrue(gameAction4.getProduced().contains("gold"), "Action should produce gold");
    }

    @Test
    public void loadNarrationTest(){
        GameAction gameAction = findActionByTrigger(basicActions, "unlock");
        assertNotNull(gameAction, "Unlock action does not exist");
        assertEquals("You unlock the trapdoor and see steps leading down into a cellar", gameAction.getNarration(), "Narration wrong");

        GameAction gameAction2 = findActionByTrigger(basicActions, "chop");
        assertNotNull(gameAction2, "chop action does not exist");
        assertEquals("You cut down the tree with the axe",  gameAction2.getNarration(), "Narration wrong");

        GameAction gameAction3 = findActionByTrigger(extendActions, "blow");
        assertNotNull(gameAction3, "blow action does not exist");
        assertEquals("You blow the horn and as if by magic, a lumberjack appears !", gameAction3.getNarration(), "Narration wrong");
    }
}
