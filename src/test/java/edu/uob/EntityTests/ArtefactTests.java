package edu.uob.EntityTests;

import edu.uob.Entities.Artefact;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ArtefactTests {
    /*
    - 构造后 name / description 对不对
- artefact 初始状态对不对
     */
    @Test
    void testArtefactNameDescription()
    {
        Artefact artefact = new Artefact("axe", "A stone axe");
        assertEquals("axe", artefact.getName());
        assertEquals("A stone axe", artefact.getDescription());
    }

    @Test
    void testArtefactCreatedSuccessfully()
    {
        Artefact artefact = new Artefact("key", "A small key");
        assertNotNull(artefact);
    }






}
