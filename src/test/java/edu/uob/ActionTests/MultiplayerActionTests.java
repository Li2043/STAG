package edu.uob.ActionTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class MultiplayerActionTests {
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

    @Test
    public void testPlayerNamesAreCaseSensitive() {
        sendCommand(extendedGameServer, "simon: get axe");

        String lowerSimonInv = sendCommand(extendedGameServer, "simon: inv").toLowerCase();
        assertTrue(lowerSimonInv.contains("axe"), "lowercase simon should have axe");
        String upperSimonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(upperSimonInv.contains("axe"), "uppercase Simon is a different player so should not have axe");
    }

    @Test
    public void testCannotGetThingsFromOtherPlayerInv() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Sam: goto forest");
        sendCommand(extendedGameServer, "Sam: get key");
        String samLook = sendCommand(extendedGameServer, "Sam: inv").toLowerCase();
        assertFalse(samLook.contains("key"), "Sam should not get key from Simon's inv");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("key"), "Simon should still have the key");
    }

    @Test
    public void testCannotUsekeyInOtherPlayerInv() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Sam: unlock trapdoor with key");
        String samLook = sendCommand(extendedGameServer, "Sam: look").toLowerCase();
        assertFalse(samLook.contains("cellar"), "Sam should not unlock trapdoor using Simon's key");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("key"), "Simon should still have the key");
    }

    @Test
    public void testCannotUsekeyInOtherPlayerInvWithPartialCommand() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: get key");
        sendCommand(extendedGameServer, "Simon: goto cabin");

        sendCommand(extendedGameServer, "Sam: unlock trapdoor");

        String samLook = sendCommand(extendedGameServer, "Sam: look").toLowerCase();
        assertFalse(samLook.contains("cellar"), "Sam should not unlock trapdoor using Simon's key with Partial Command");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("key"), "Simon should still have the key");
    }

    @Test
    public void testCannotUseAxeInOtherPlayerInv() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Kitty: goto forest");
        sendCommand(extendedGameServer, "Kitty: cut down tree with axe");

        String kittyLook = sendCommand(extendedGameServer, "Kitty: look").toLowerCase();
        assertTrue(kittyLook.contains("tree"), "Tree should still be present if Kitty cannot use Simon's axe");
        assertFalse(kittyLook.contains("log:"), "Log should not be produced if Kitty cannot use Simon's axe");


        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("axe"), "Simon should still have the axe");
    }

    @Test
    public void testCannotUseCoinInOtherPlayerInv() {
        sendCommand(extendedGameServer, "Simon: get coin");

        sendCommand(extendedGameServer, "Jenny : goto forest");
        sendCommand(extendedGameServer, "Jenny : get key");
        sendCommand(extendedGameServer, "Jenny : goto cabin");
        sendCommand(extendedGameServer, "Jenny : unlock trapdoor with key");
        sendCommand(extendedGameServer, "Jenny : goto cellar");
        sendCommand(extendedGameServer, "Jenny: pay elf with coin");

        String jennyLook = sendCommand(extendedGameServer, "Jenny: look").toLowerCase();
        assertFalse(jennyLook.contains("shovel"), "Jenny should not pay elf get shovel using Simon's coin");
        assertTrue(jennyLook.contains("elf"), "Jenny should not pay elf . Elf should still be in cellar");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("coin"), "Coin still in Simon's inv");
    }

    @Test
    public void testCannotUseProducedLogInOtherPlayerInventory() {
        sendCommand(extendedGameServer, "Simon: get axe");
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Simon: cut down tree with axe");
        sendCommand(extendedGameServer, "Simon: get log");

        sendCommand(extendedGameServer, "Jenny: goto forest");
        sendCommand(extendedGameServer, "Jenny: goto riverbank");
        sendCommand(extendedGameServer, "Jenny: bridge river with log");

        String jennyLook = sendCommand(extendedGameServer, "Jenny: look").toLowerCase();
        assertFalse(jennyLook.contains("clearing"), "Jenny should not create a path to clearing using Simon's log");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("log"), "Log should still be in Simon's inv");
    }


    @Test
    public void testCannotUseProducedShovelInOtherPlayerInventoryToDig() {
        sendCommand(extendedGameServer, "Simon : goto forest");
        sendCommand(extendedGameServer, "Simon : get key");
        sendCommand(extendedGameServer, "Simon : goto cabin");
        sendCommand(extendedGameServer, "Simon : get coin");
        sendCommand(extendedGameServer, "Simon : unlock trapdoor with key");
        sendCommand(extendedGameServer, "Simon : goto cellar");
        sendCommand(extendedGameServer, "Simon: pay elf with coin");
        sendCommand(extendedGameServer, "Simon: get shovel");
        String simonInv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv.contains("shovel"), "Simon should have the produced shovel");

        sendCommand(extendedGameServer, "Jenny: get axe");
        sendCommand(extendedGameServer, "Jenny: goto forest");
        sendCommand(extendedGameServer, "Jenny: cut down tree with axe");
        sendCommand(extendedGameServer, "Jenny: get log");
        sendCommand(extendedGameServer, "Jenny: goto riverbank");
        sendCommand(extendedGameServer, "Jenny: bridge river with log");
        sendCommand(extendedGameServer, "Jenny: goto clearing");
        sendCommand(extendedGameServer, "Jenny: dig ground with shovel");

        String jennyLook = sendCommand(extendedGameServer, "Jenny: look").toLowerCase();
        assertTrue(jennyLook.contains("ground:"), "Ground should still be present if Jenny cannot use Simon's shovel");
        assertFalse(jennyLook.contains("gold"), "Gold should not be produced if action is blocked");
        assertFalse(jennyLook.contains("hole"), "Hole should not be produced if action is blocked");
        String simonInv2 = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(simonInv2.contains("shovel"), "Simon should still have the produced shovel");
    }

    @Test
    public void testConsumedItemCannotBeUsedByOtherPlayer() {
        sendCommand(extendedGameServer, "Simon: get potion");
        sendCommand(extendedGameServer, "Simon: drink potion");
        String lilyLook = sendCommand(extendedGameServer, "Jenny: look").toLowerCase();
        assertFalse(lilyLook.contains("potion"), "Potion should not exist after Simon consumed it");

        String lilyBefore = sendCommand(extendedGameServer, "Jenny: health").toLowerCase();
        sendCommand(extendedGameServer, "Jenny: drink potion");
        String lilyAfter = sendCommand(extendedGameServer, "Jenny: health").toLowerCase();
        assertEquals(lilyBefore, lilyAfter, "Jenny health should not change because potion has already been consumed");
    }

    @Test
    public void testLookShowPlayersInSameLocations() {
        sendCommand(extendedGameServer, "Simon: goto forest");
        sendCommand(extendedGameServer, "Tim: goto forest");

        String simonLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(simonLook.contains("tim"), "Simon should see Tim when they are both in forest");

        String timLook = sendCommand(extendedGameServer, "Tim: look").toLowerCase();
        assertTrue(timLook.contains("simon"), "Tim should see Simon when they are both in forest");
    }

    @Test
    public void testLookDoesNotShowPlayersInDifferentLocations() {
        sendCommand(extendedGameServer, "Simon: goto forest");

        String simonLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(simonLook.contains("tim"), "Simon should see not Tim when they are in different locations");

        String timLook = sendCommand(extendedGameServer, "Tim: look").toLowerCase();
        assertFalse(timLook.contains("simon"), "Tim should not see Simon when they are in different locations");
    }


}