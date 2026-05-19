package edu.uob;

import edu.uob.Entities.Artefact;
import edu.uob.Entities.Location;
import edu.uob.LoaderParser.EntityLoader;
import edu.uob.helper.CommandValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CommandValidatorTests {

    private GameWorld world;
    private Location cabin;


    @BeforeEach
    public void setup() {
        EntityLoader loader = new EntityLoader();
        File entityFile = new File("config" + File.separator + "basic-entities.dot");
        world = loader.loadEntity(entityFile);
        cabin = world.getLocation("cabin");
    }

    @Test
    public void testNoExtraneousEntityInCabinArtefacts() {
        String[] tokens = {"get", "axe"};
        Set<Artefact> artefacts = cabin.getArtefacts();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, artefacts);
        assertFalse(result, "axe is in cabin, should not be treated as extraneous");
    }

    @Test
    public void testExtraneousArtefactDetected() {
        String[] tokens = {"get", "axe", "key"};
        Set<Artefact> artefacts = cabin.getArtefacts();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, artefacts);
        assertTrue(result, "key is not in cabin artefacts, should be treated as extraneous");
    }

    @Test
    public void testExtraneousLocationDetected() {
        String[] tokens = {"get", "axe", "forest"};
        Set<Artefact> artefacts = cabin.getArtefacts();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, artefacts);
        assertTrue(result, "forest is a game entity but not a cabin artefact, should be extraneous");
    }

    @Test
    public void testDecorationWordsAreIgnored() {
        String[] tokens = {"please", "get", "the", "axe"};
        Set<Artefact> artefacts = cabin.getArtefacts();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, artefacts);
        assertFalse(result, "normal decoration words should not be treated as extraneous entity");
    }

    @Test
    public void testNoExtraneousEntityInPaths() {
        String[] tokens = {"goto", "forest"};
        Set<Location> paths = cabin.getPaths();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, paths);
        assertFalse(result, "forest is a valid path from cabin, should not be extraneous");
    }

    @Test
    public void testExtraneousPathEntityDetected() {
        String[] tokens = {"goto", "forest", "axe"};
        Set<Location> paths = cabin.getPaths();

        boolean result = CommandValidator.checkExtraneousEntity(tokens, world, paths);
        assertTrue(result, "axe is not a path, should be treated as extraneous");
    }

    @Test
    public void testNullTokensReturnFalse() {
        boolean result = CommandValidator.checkExtraneousEntity(null, world, cabin.getArtefacts());
        assertFalse(result, "null tokens should just return false");
    }
}