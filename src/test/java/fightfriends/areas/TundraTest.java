package fightfriends.areas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TundraTest {
    public static AreaFactory areaFactory = new AreaFactory();

    @Test
    void preservesNameAndIdentifiesType() {
        Area subject = areaFactory.createTundra("Example");

        assertEquals("Example", subject.getName());
        assertEquals("Tundra", subject.getBiome());
    }

    @Test
    void contentChancesAddUpToOne() {
        Area subject = areaFactory.createTundra("Example");
        double totalChance = subject.getContentChances().values().stream().mapToDouble(Double::doubleValue).sum();

        assertEquals(1.0, subject.getChanceOfContent());
        assertEquals(1.0, totalChance, 1e-9);
        for (AreaContent content : AreaContent.values()) {
            assertNotNull(subject.getContentChances().get(content));
        }
    }
}
