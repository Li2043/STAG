package edu.uob.ActionTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class ActionRulesTests {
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


//
    private void fetchKeyBackToCabin(String playerName) {
        sendCommand(extendedGameServer, playerName + ": goto forest");
        sendCommand(extendedGameServer, playerName + ": get key");
        sendCommand(extendedGameServer, playerName + ": goto cabin");
    }
//


//- extraneous entities

    @Test
    public void testExtraneousEntityLocationDoesNotWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor with key in the Cabin");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(look.contains("cellar"), "Extraneous entity should not work, trapdoor shouldn't open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(inv.contains("key"), "xtraneous entity should not work, key shouldn't consume");
    }

    @Test
    public void testExtraneousEntityCharacterDoesNotWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor with key. Don't tell the elf");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(look.contains("cellar"), "Extraneous entity should not work, trapdoor shouldn't open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(inv.contains("key"), "xtraneous entity should not work, key shouldn't consume");
    }

//    @Test
//    public void testExtraneousEntityPlayerDoesNotWork() {
//        fetchKeyBackToCabin("Simon");
//        sendCommand(extendedGameServer, "Lily: look");
//        sendCommand(extendedGameServer, "Simon: Hello Lily, unlock trapdoor with key.");
//        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
//        assertFalse(look.contains("cellar"), "Extraneous entity should not work, trapdoor shouldn't open");
//        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
//        assertTrue(inv.contains("key"), "extraneous entity should not work, key shouldn't consume");
//    }


    @Test
    public void testExtraneousEntityArtefactDoesNotWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock potion trapdoor with key");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(look.contains("cellar"), "Extraneous entity should not work, trapdoor shouldn't open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(inv.contains("key"), "extraneous entity should not work, key shouldn't consume");
    }



//- composite commands

    @Test
    public void testCompositeBuiltInCommandDoesNotWork() {
        String beforeGet = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        sendCommand(extendedGameServer, "Simon: get axe and coin");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("axe"), "Composite built-in command should not work, axe shouldn't be got");
        assertFalse(inv.contains("coin"), "Composite built-in command should not work, coin shouldn't be got");
        String afterGet = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertEquals(beforeGet, afterGet, "Composite built-in command should not work, world shouldn't be changed");
    }
//
//- ambiguous commands


    @Test
    public void testCommandWithNoSubjectDoesNotWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(look.contains("cellar"), "Command with no subject shouldn't work, trapdoor should not open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();

        assertTrue(inv.contains("key"), "Command with no subject shouldn't work, key should not consume");
    }

//- decorated commands
    @Test
    public void testDecoratedCommandStillWorks() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: Hello! please unlock the trapdoor with this good key, thanks");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();

        assertTrue(look.contains("cellar"), "Decorated command should not block unlocking trapdoor");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "Decorated command should not block using key");
    }


//- variable whitespaces

    @Test
    public void testVariableWhitespaceStillWorks() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon   :    unlock     trapdoor             key");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Whitespaces should not block unlocking trapdoor");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "Whitespaces should not block using key");
    }

    @Test
    public void testVariableWhitespaceInWordsNotWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon   :    un lock     trap door             ke  y");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertFalse(look.contains("cellar"), "Whitespaces inside word should not be accepted, trapdoor shouldn't open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(inv.contains("key"), "Whitespaces inside word should not be accepted, key shouldn't consume");
    }

//- word ordering

    @Test
    public void testWordOrderStillWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: Use key to unlock trapdoor");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "word order should not block unlocking trapdoor");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "word order should still consume key");
    }

    @Test
    public void testWordOrderWithGrammarErrorStillWork() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock key trapdoor");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "word order with grammar error should not block unlocking trapdoor");
    }


//- partial command

    @Test
    public void testPartialCommandTrapdoorStillWorks() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock trapdoor");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Partial command with one subject should work, trapdoor should open");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "Partial command with one subject should work, key should consume");
    }
    @Test
    public void testPartialCommandKeyStillWorks() {
        fetchKeyBackToCabin("Simon");
        sendCommand(extendedGameServer, "Simon: unlock key");
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cellar"), "Partial command with one subject should work, trapdoor should open with key");
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("key"), "Partial command with one subject should work, key should consume");
    }

}



