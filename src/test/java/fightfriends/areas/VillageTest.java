package fightfriends.areas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillageTest {
    public static AreaFactory areaFactory = new AreaFactory();

    @Test
    void preservesNameAndIdentifiesType() {
        Area subject = areaFactory.createVillage("Example");

        assertEquals("Example", subject.getName());
        assertEquals("Village", subject.getBiome());
    }

    @Test
    void neverSpawnsContentRandomly() {
        Area subject = areaFactory.createVillage("Example");

        assertEquals(0.0, subject.getChanceOfContent());
        assertTrue(subject.getContentChances().isEmpty());
        assertNull(subject.chooseContent(0));
    }
}
