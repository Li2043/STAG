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

public class MultipleWordTriggerTests {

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

    private File writeEntitiesFile(String content) throws Exception {
        Path entitiesPath = tempDir.resolve("MultiWordTriggerEntities.dot");
        Files.writeString(entitiesPath, content);
        return entitiesPath.toFile();
    }

    private File writeActionsFile(String content) throws Exception {
        Path actionsPath = tempDir.resolve("MultiWordTriggerActions.xml");
        Files.writeString(actionsPath, content);
        return actionsPath.toFile();
    }

    @BeforeEach
    public void setUp() {
        try {
            String entitiesFileDOT =
                    "digraph layout {\n" +
                        "subgraph locations {\n" +
                            "subgraph cluster001 {\n" +
                            "room [description=\"A small room\"];\n" +
                                "subgraph artefacts {\n" +
                                    "axe [description=\"A sharp axe\"];\n" +
                                "}\n" +
                            "}\n" +

                            "subgraph cluster002 {\n" +
                            "forest [description=\"A dark forest\"];\n" +
                                "subgraph furniture {\n" +
                                    "tree [description=\"A tall tree\"];\n" +
                                "}\n" +
                            "}\n" +

                            "subgraph cluster999 {\n" +
                            "storeroom [description=\"storeroom\"];\n" +
                                "subgraph artefacts {\n" +
                                    "log [description=\"A wooden log\"];\n" +
                                "}\n" +
                            "}\n" +
                        "}\n" +

                        "subgraph paths {\n" +
                            "room -> forest;\n" +
                            "forest -> room;\n" +
                        "}\n" +
                    "}\n";

            String actionsFileXML =
                    "<actions>\n" +
                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>cut down</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>" +
                                "<entity>tree</entity>" +
                                "<entity>axe</entity>" +
                            "</subjects>\n" +
                            "<consumed>" +
                                "<entity>tree</entity>" +
                            "</consumed>\n" +
                            "<produced>" +
                                "<entity>log</entity>" +
                            "</produced>\n" +
                            "<narration>You cut down the tree and make a log</narration>\n" +
                        "</action>\n" +
                    "</actions>\n";

            File entitiesFile = writeEntitiesFile(entitiesFileDOT);
            File actionsFile = writeActionsFile(actionsFileXML);
            server = new GameServer(entitiesFile, actionsFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testMultiWordTriggerWithDecorationInsideNotOK() {
        sendCommand(server, "Simon: get axe");
        sendCommand(server, "Simon: goto forest");
        sendCommand(server, "Simon: cut something down tree with axe");
        String look = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(look.contains("tree:"), "tree shouldn't be cut down, because trigger has decoration work inside");
        assertFalse(look.contains("log:"), "log shouldn't be produced because trigger has decoration work inside");
    }

    @Test
    public void testMultiWordTriggerWithDecorationOutsideOK() {
        sendCommand(server, "Simon: get axe");
        sendCommand(server, "Simon: goto forest");
        sendCommand(server, "Simon: Please cut down tree with axe");
        String look = sendCommand(server, "Simon: look").toLowerCase();
        assertFalse(look.toLowerCase().contains("tree:"), "tree should be cut down");
        assertTrue(look.toLowerCase().contains("log:"), "log should be produced");
    }

}
