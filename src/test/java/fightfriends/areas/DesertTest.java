package fightfriends.areas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DesertTest {
    public static AreaFactory areaFactory = new AreaFactory();

    @Test
    void preservesNameAndIdentifiesType() {
        Area subject = areaFactory.createDesert("Example");

        assertEquals("Example", subject.getName());
        assertEquals("Desert", subject.getBiome());
    }

    @Test
    void contentChancesAddUpToOne() {
        Area subject = areaFactory.createDesert("Example");
        double totalChance = subject.getContentChances().values().stream().mapToDouble(Double::doubleValue).sum();

        assertEquals(0.5, subject.getChanceOfContent());
        assertEquals(1.0, totalChance, 1e-9);
        for (AreaContent content : AreaContent.values()) {
            assertNotNull(subject.getContentChances().get(content));
        }
    }
}
