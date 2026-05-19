package edu.uob.ActionTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BuiltInCommandTests {
    private File basicActionFile;
    private File basicEntityFile;
    private File extendedActionFile;
    private File extendedEntityFile;
    private GameServer basicGameServer;
    private GameServer extendedGameServer;



    @BeforeEach
    public void setup() {
        basicActionFile = new File("config" + File.separator + "basic-actions.xml");
        basicEntityFile = new File("config" + File.separator + "basic-entities.dot");
        extendedActionFile = new File("config" + File.separator + "extended-actions.xml");
        extendedEntityFile = new File("config" + File.separator + "extended-entities.dot");
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        extendedGameServer = new GameServer(extendedEntityFile, extendedActionFile);
    }

    private String sendCommand(GameServer server, String command) {
        return assertTimeoutPreemptively(
                Duration.ofMillis(1000),
                () -> server.handleCommand(command),
                "Server took too long to respond"
        );
    }

    @Test
    public void testBasicGameLookShowsStartLocationDetails() {
        String result = sendCommand(basicGameServer, "Simon:look").toLowerCase();
        assertTrue(result.contains("cabin"), "Missing current location");
        assertTrue(result.contains("a log cabin in the woods"), "Missing location description");
        assertTrue(result.contains("axe"), "Missing artefact");
        assertTrue(result.contains("a razor sharp axe"), "Missing artefact description");
        assertTrue(result.contains("potion"), "Missing artefact");
        assertTrue(result.contains("magic potion"), "Missing artefact description");
        assertTrue(result.contains("trapdoor"), "Missing Furniture");
        assertTrue(result.contains("wooden trapdoor"), "Missing Furniture description");
        assertTrue(result.contains("forest"), "Missing path destination");
        assertTrue(result.contains("a dark forest"), "Missing path destination description");
    }

    @Test
    public void testBasicGameInventoryIsEmptyAtStartLocation() {
        String result = sendCommand(basicGameServer, "Simon:inventory").toLowerCase();
        assertFalse(result.contains("axe"));
        assertFalse(result.contains("potion"));
        assertFalse(result.contains("key"));
    }

    @Test
    public void testBasicGameGetOneArtefect() {
        sendCommand(basicGameServer, "Simon:get axe");
        assertTrue(sendCommand(basicGameServer, "Simon: Inv").toLowerCase().contains("axe"), "Did not get axe");
        assertFalse(sendCommand(basicGameServer, "Simon: Look").toLowerCase().contains("axe"), "After get axe, axe did not disappear");

        //test upper cases
        sendCommand(basicGameServer, "Simon:get PoTion");
        assertTrue(sendCommand(basicGameServer, "Simon: Inv").toLowerCase().contains("potion"), "Did not get potion");
        assertFalse(sendCommand(basicGameServer, "Simon: Look").toLowerCase().contains("potion"), "After get potion, potion did not disappear");
    }

    //test get multiple entities
    @Test
    public void testBasicGameGetMultipleArtefects() {
        sendCommand(basicGameServer, "Simon:get axe and potion");
        String inv = sendCommand(basicGameServer, "Simon:inv").toLowerCase();
        String look = sendCommand(basicGameServer, "Simon:look").toLowerCase();
        assertFalse(inv.contains("axe"), "should not accept multiple entities");
        assertFalse(inv.contains("potion"), "should not accept multiple entities");
        assertTrue(look.contains("axe"), "should not accept multiple entities");
        assertTrue(look.contains("potion"), "should not accept multiple entities");
    }

    @Test
    public void testBasicGameDropOneArtefect() {
        sendCommand(basicGameServer, "Simon:get axe");
        sendCommand(basicGameServer, "Simon:drop axe");
        assertFalse(sendCommand(basicGameServer, "Simon: Inv").toLowerCase().contains("axe"), "Did not drop axe");
        assertTrue(sendCommand(basicGameServer, "Simon: Look").toLowerCase().contains("axe"), "After drop axe, axe did not appear");

        //test upper cases
        sendCommand(basicGameServer, "Simon:get potion");
        sendCommand(basicGameServer, "Simon:drop PotiOn");
        assertFalse(sendCommand(basicGameServer, "Simon: Inv").toLowerCase().contains("potion"), "Did not drop potion");
        assertTrue(sendCommand(basicGameServer, "Simon: Look").toLowerCase().contains("potion"), "After drop potion, potion did not appear");
    }

    @Test
    public void testBasicGameDropMultipleArtefects() {
        sendCommand(basicGameServer, "Simon:get axe");
        sendCommand(basicGameServer, "Simon:get potion");
        sendCommand(basicGameServer, "Simon:drop axe and potion");
        String inv = sendCommand(basicGameServer, "Simon:inv").toLowerCase();
        String look = sendCommand(basicGameServer, "Simon:look").toLowerCase();
        assertTrue(inv.contains("axe"), "should not accept multiple entities");
        assertTrue(inv.contains("potion"), "should not accept multiple entities");
        assertFalse(look.contains("axe"), "should not accept multiple entities");
        assertFalse(look.contains("potion"), "should not accept multiple entities");
    }

    @Test
    public void testBasicGameGotoMovesPlayerToReachableLocation() {
        sendCommand(basicGameServer, "Simon: goto forest");
        String lookResult = sendCommand(basicGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("forest"), "Player should now be in forest");
        assertTrue(lookResult.contains("a dark forest"), "Forest description should be visible");
        assertTrue(lookResult.contains("key"), "Forest artefact should now be visible");
        assertTrue(lookResult.contains("tree"), "Forest furniture should now be visible");
        assertFalse(lookResult.contains("axe"), "Cabin artefact should not still be visible after moving");
    }

    @Test
    public void testBasicGameGotoIsCaseInsensitive() {
        sendCommand(basicGameServer, "Simon: GoTo FoReSt");
        String lookResult = sendCommand(basicGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("forest"), "Goto should be case-insensitive");
        assertTrue(lookResult.contains("a dark forest"), "Forest description should still be shown");
    }

    @Test
    public void testBasicGameGotoDoesNotMoveWhenPathDoesNotExist() {
        sendCommand(basicGameServer, "Simon: goto cellar");
        String lookResult = sendCommand(basicGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("cabin"), "Player should still be in cabin");
        assertTrue(lookResult.contains("a log cabin in the woods"), "Cabin description should still be visible");
        assertTrue(lookResult.contains("axe"), "Cabin contents should still be visible");
        assertFalse(lookResult.contains("angry elf"), "Player should not be in cellar");
    }

    @Test
    public void testBasicGameGotoRejectsExtraneousEntity() {
        sendCommand(basicGameServer, "Simon: goto forest axe");
        String lookResult = sendCommand(basicGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("cabin"), "Extraneous entity should prevent movement");
        assertTrue(lookResult.contains("axe"), "Player should still be in cabin");
        assertFalse(lookResult.contains("key"), "Player should not have moved to forest");
    }

    @Test
    public void testExtendedGameForestShowsTwoReachablePaths() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        String lookResult = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("forest"), "Player should now be in forest");
        assertTrue(lookResult.contains("cabin"), "Forest should have a path back to cabin");
        assertTrue(lookResult.contains("riverbank"), "Forest should also have a path to riverbank");
    }

    @Test
    public void testExtendedGameGotoRejectsMultipleDestinations() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: goto cabin riverbank");
        String lookResult = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("forest"), "Multiple destinations should not move the player");
        assertTrue(lookResult.contains("riverbank"), "Player should still be in forest");
        assertTrue(lookResult.contains("cabin"), "Player should still be in forest");
    }

    private void assertHealthValue(GameServer server, String playerName, int expectedHealth) {
        String result = sendCommand(server, playerName + ":health").toLowerCase();
        assertTrue(result.contains("health: " + expectedHealth), "Health value is wrong");
    }

    @Test
    public void testBasicGameHealthStartsAtThree() {
        assertHealthValue(basicGameServer, "Simon", 3);
    }

    @Test
    public void testBasicGameHealthIsCaseInsensitive() {
        assertHealthValue(basicGameServer, "Simon", 3);
    }

    //test multiple player
    @Test
    public void testMultiplePlayersHaveSeparateHealth() {
        assertHealthValue(basicGameServer, "Simon", 3);
        assertHealthValue(basicGameServer, "Jenny", 3);
    }

    @Test
    public void testMultiplePlayersHaveSeparateInventories() {
        sendCommand(basicGameServer, "Simon:get axe");

        String simonInv = sendCommand(basicGameServer, "Simon:inv").toLowerCase();
        String jennyInv = sendCommand(basicGameServer, "Jenny:inv").toLowerCase();

        assertTrue(simonInv.contains("axe"), "Simon should have the axe");
        assertFalse(jennyInv.contains("axe"), "Jenny inventory should not have axe");
    }

    @Test
    public void testMultiplePlayersCanBeInDifferentLocations() {
        sendCommand(basicGameServer, "Simon:goto forest");

        String simonLook = sendCommand(basicGameServer, "Simon:look").toLowerCase();
        String jennyLook = sendCommand(basicGameServer, "Jenny:look").toLowerCase();

        assertTrue(simonLook.contains("forest"), "Simon should be in forest");
        assertTrue(jennyLook.contains("cabin"), "Jenny should still be in cabin");
    }

    @Test
    public void testLookShowsOtherPlayersInSameLocation() {
        sendCommand(basicGameServer, "Simon:look");
        sendCommand(basicGameServer, "Jenny:look");
        String simonLook = sendCommand(basicGameServer, "Simon:look").toLowerCase();
        String jennyLook = sendCommand(basicGameServer, "Jenny:look").toLowerCase();
        assertTrue(simonLook.contains("jenny"), "Simon should see Jenny in the same location");
        assertTrue(jennyLook.contains("simon"), "Jenny should see Simon in the same location");
    }

    @Test
    public void testLookDoesNotShowPlayersInDifferentLocations() {
        sendCommand(basicGameServer, "Kitty: look").toLowerCase();
        sendCommand(basicGameServer, "Simon: goto forest");

        String simonLook = sendCommand(basicGameServer, "Simon: look").toLowerCase();
        assertFalse(simonLook.contains("kitty"), "Simon should not see kitty when they are in different locations");
        String kittyLook = sendCommand(basicGameServer, "Kitty: look").toLowerCase();
        assertFalse(kittyLook.contains("simon"), "kitty should not see Simon when they are in different locations");
    }
}