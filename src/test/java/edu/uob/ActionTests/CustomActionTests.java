package edu.uob.ActionTests;
import java.io.File;
import java.time.Duration;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

public class CustomActionTests {
    private File extendedActionFile;
    private File extendedEntityFile;
    private GameServer extendedGameServer;


    @BeforeEach
    public void setup() {
        extendedActionFile = new File("config" + File.separator + "extended-actions.xml");
        extendedEntityFile = new File("config" + File.separator + "extended-entities.dot");
        extendedGameServer = new GameServer(extendedEntityFile, extendedActionFile);
    }

    private String sendCommand(GameServer server, String command) {
        return assertTimeoutPreemptively(
                Duration.ofMillis(1000),
                () -> server.handleCommand(command),
                "Server took too long to respond"
        );
    }

    private void gotoCellar(String playerName) {
        sendCommand(extendedGameServer, playerName + ": goto forest");
        sendCommand(extendedGameServer, playerName + ": get key");
        sendCommand(extendedGameServer, playerName + ": goto cabin");
        sendCommand(extendedGameServer, playerName + ": unlock trapdoor with key");
        sendCommand(extendedGameServer, playerName + ": goto cellar");
    }

    @Test
    public void testCaseInsensitive() {
        sendCommand(extendedGameServer, "Simon: gOto ForEst");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("forest"), "Player should goto forest, should be case insensitive");
    }

    @Test
    public void testExtraSpacesDontMatter() {
        sendCommand(extendedGameServer, "Simon: goto     forest");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("forest"), "Player should goto forest, should be case insensitive");
    }

    @Test
    public void testUnlockTrapdoorCreatePathConsumeKey() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor with key");
        //consume key
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "Key should be consumed after unlocking trapdoor");
        //create path
        String lookPath = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookPath.contains("cellar"), "Unlock should create a path to cellar");
    }

    @Test
    public void testUnlockWithOneSubjectTrapdoor() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Partial command should work and unlock trapdoor");
    }

    @Test
    public void testUnlockWithOneSubjectKeySucceed() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: unlock key");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Partial command should work and unlock trapdoor");
    }

    @Test
    public void testUnlockOneSubjectUnavailableFail() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Sam: unlock trapdoor");
        String samLook = sendCommand(extendedGameServer, "Sam: look").toLowerCase();
        assertFalse(samLook.contains("cellar"), "Action should fail when one of the two subjects is unavailable");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("key"), "Simon should still have the key");
    }

    @Test
    public void testSubjectWordOrderDoesNotMatter() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: trapdoor key unlock ");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Partial command should work and unlock trapdoor");
    }


    @Test
    public void testUnlockExtraneousEntityDoesNotWork() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: potion unlock trapdoor with key");
        String lookPath = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(lookPath.contains("cellar"), "Extraneous entity should not work, trapdoor should not be unlocked");
        String inv = sendCommand(extendedGameServer, "Simon: inventory").toLowerCase();
        assertTrue(inv.contains("key"), "Extraneous entity should not work, key should still be in inventory");
    }


    @Test
    public void testCutDownTreeProduceLogConsumeTree() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut down tree with axe");

        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("log"), "After cut down tree, Log should be produced");
        assertFalse(look.contains("tree"), "After cut down tree, tree should be consumed");

    }

    @Test
    public void testProducedLogNotGOtoInv() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut tree with axe");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("log:"), "After cut down tree, Log should not be in inventory");
        assertTrue(inv.contains("axe"), "Axe should still be in inventory");
    }

    @Test
    public void testProducedLogNotDuplicate() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut tree with axe");
        sendCommand(extendedGameServer, "Simon: get log");

        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(inv.contains("log"), "Log should be in inventory");
        assertFalse(look.contains("log:"), "Log should not be in forest");

    }

    @Test
    public void testConsumedLogDisappearClearingProduced() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut tree with axe");
        sendCommand(extendedGameServer, "Simon: get log");
        sendCommand(extendedGameServer, "Simon: goto riverbank");
        sendCommand(extendedGameServer, "Simon: bridge river with log");
        String invAfterBridge = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(invAfterBridge.contains("log"), "log should be consumed after bridge action");
        String riverbankLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(riverbankLook.contains("clearing"), "bridge action should produce a path to clearing");
    }

    @Test
    public void testCutTreeEqualsCutDownTree() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut tree with axe");

        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("log"), "After cut down tree, Log should be produced");
        assertFalse(look.contains("tree"), "After cut down tree, tree should be consumed");
    }

    @Test
    public void testCutDownWithDecorationWordStillWorks() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut tree with a sharp stone axe");

        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("log"), "After cut down tree, Log should be produced");
        assertFalse(look.contains("tree"), "After cut down tree, tree should be consumed");
    }


    @Test
    public void testPayElfProducesShovelConsumesCoin() {
        sendCommand(extendedGameServer, "Simon: get coin");
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: pay elf with coin");
        String inv = sendCommand(extendedGameServer, "Simon: inventory").toLowerCase();
        assertFalse(inv.contains("coin"), "After pay elf, oin should be consumed");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("shovel"), "Shovel should be produced in cellar");
    }

    @Test
    public void testBridgeRiverProducesClearingPathAndConsumesLog() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut down tree with axe");
        sendCommand(extendedGameServer, "Simon: get log");
        sendCommand(extendedGameServer, "Simon: goto riverbank");
        sendCommand(extendedGameServer, "Simon: bridge river with log");
        String lookPath = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookPath.contains("clearing"), "After bridge river, path to clearing should be produced");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("log"), "After bridge river, Log should be produced");
    }

    @Test
    public void testDigGroundWithShovelProducesGoldAndHole() {
        sendCommand(extendedGameServer, "Simon: get coin");
        sendCommand(extendedGameServer, "Simon: get axe");
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: pay elf with coin");
        sendCommand(extendedGameServer, "Simon: get shovel");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut down tree");
        sendCommand(extendedGameServer, "Simon: get log");
        sendCommand(extendedGameServer, "Simon: goto riverbank");
        sendCommand(extendedGameServer, "Simon: bridge river");
        sendCommand(extendedGameServer, "Simon: goto clearing");
        sendCommand(extendedGameServer, "Simon: dig ground with shovel");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("gold"), "After Digging, gold should produced");
        assertTrue(look.contains("hole"), "After Digging, a hole should produced");
        assertFalse(look.contains("ground:"), "After Digging, ground should consumed");
    }



    @Test
    public void testProducedLocationAddsPathFromCurrentLocation() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        String beforeUnlockLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(beforeUnlockLook.contains("cellar:"), "Cabin should not have path to cellar before unlock");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor with key");
        String afterUnlockLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(afterUnlockLook.contains("cellar:"), "Cabin should have path to cellar after unlock");
        sendCommand(extendedGameServer, "Simon: goto cellar");
        String cellarLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(cellarLook.contains("cellar"), "Player should be able to move to cellar after unlock");
    }

    @Test
    public void testTwoTriggersFromSameActionOK() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: chop or cut tree with axe");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("log:"), "log should be produced when command has two triggers from the same action");
        assertFalse(look.contains("tree:"), "tree should be consumed when command has two triggers from the same action");
    }

    @Test
    public void testBlowHornTwiceDoesNotDuplicateLumberjack() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: goto riverbank");
        sendCommand(extendedGameServer, "Simon: blow horn");
        sendCommand(extendedGameServer, "Simon: blow horn");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("lumberjack:"), "lumberjack should be produced after blowing horn");
        sendCommand(extendedGameServer, "Simon: blow horn");
        int firstLumberjack = look.indexOf("lumberjack:");
        int duplicateLumberjack = look.lastIndexOf("lumberjack:");
        assertEquals(firstLumberjack, duplicateLumberjack, "Blow horn twice should not create two lumberjacks");
    }

}

