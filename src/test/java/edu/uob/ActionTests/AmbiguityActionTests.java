package edu.uob.ActionTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class AmbiguityActionTests {

    private GameServer server;

    @TempDir
    Path tempDir;

    private String sendCommand(GameServer server, String command) {
        return assertTimeoutPreemptively(
                Duration.ofMillis(1000),
                () -> server.handleCommand(command),
                "Server took too long to respond"
        );
    }

    private File writeActionsFile(String content) throws Exception {
        Path actionsPath = tempDir.resolve("AmbiguityActions.xml");
        Files.writeString(actionsPath, content);
        return actionsPath.toFile();
    }

    @BeforeEach
    public void setUp() {
        try {
            File entitiesFile = new File("config" + File.separator + "basic-entities.dot");
            String actionsFileXML =
                    "<actions>\n" +
                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>break</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>" +
                                "<entity>axe</entity>" +
                                "<entity>potion</entity>" +
                            "</subjects>\n" +
                            "<consumed>" +
                                "<entity>potion</entity>" +
                                "<entity>axe</entity>" +
                            "</consumed>\n" +
                            "<produced>" +
                                "<entity>key</entity>" +
                            "</produced>\n" +
                            "<narration>break potion with axe and find key inside</narration>\n" +
                        "</action>\n" +

                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>break</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>"+
                                "<entity>axe</entity>"+
                                "<entity>trapdoor</entity>"+
                            "</subjects>\n" +
                            "<consumed>"+
                                "<entity>trapdoor</entity>"+
                            "</consumed>\n" +
                            "<produced>"+
                            "</produced>\n" +
                            "<narration>break trapdoor with axe</narration>\n" +
                        "</action>\n" +

                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>open</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>"+
                                "<entity>axe</entity>"+
                                "<entity>trapdoor</entity>"+
                            "</subjects>\n" +
                            "<consumed>"+
                                "<entity>trapdoor</entity>"+
                            "</consumed>\n" +
                            "<produced>"+
                            "</produced>\n" +
                            "<narration>open trapdoor with axe</narration>\n" +
                        "</action>\n" +
                    "</actions>\n";

            File actionsFile = writeActionsFile(actionsFileXML);
            server = new GameServer(entitiesFile, actionsFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testAmbiguousActionDoesNotChangeWorldState() throws Exception {
        //test environment before action
        String look = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(look.contains("axe"), "Axe should be in cabin before test");
        assertTrue(look.contains("trapdoor"), "trapdoor should be in cabin before test");
        assertTrue(look.contains("potion"), "potion should not be in cabin before test");

        String ambiguousResponse = sendCommand(server, "Simon: break with axe").toLowerCase();
        assertNotNull(ambiguousResponse,"Ambiguity response should not be null");

        String lookAfterAction = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookAfterAction.contains("axe"), "Axe should not be consumed after ambiguous action");
        assertTrue(lookAfterAction.contains("potion"), "potion should not be consumed after ambiguous action");
        assertFalse(lookAfterAction.contains("key"), "log should not be produced after ambiguous action");
    }

    @Test
    public void testTwoDifferentActionTriggersInOneCommandDoesNotChangeWorldState() throws Exception {
        String lookBefore = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookBefore.contains("axe"), "Axe should be in cabin before test");
        assertTrue(lookBefore.contains("trapdoor"), "Trapdoor should be in cabin before test");

        String response = sendCommand(server, "Simon: break open trapdoor with axe").toLowerCase();
        assertNotNull(response, "Command with two different action triggers should return error message");

        String lookAfter = sendCommand(server, "Simon: look").toLowerCase();
        assertEquals(lookBefore, lookAfter, "Command with two different action triggers not OK");
        assertTrue(lookAfter.contains("axe"), "Axe should still be in cabin");
        assertTrue(lookAfter.contains("trapdoor"), "Trapdoor should still be in cabin");
    }
}
