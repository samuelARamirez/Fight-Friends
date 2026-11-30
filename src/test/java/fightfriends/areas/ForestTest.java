package fightfriends.areas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ForestTest {
    public static AreaFactory areaFactory = new AreaFactory();

    @Test
    void preservesNameAndIdentifiesType() {
        Area subject = areaFactory.createForest("Example");

        assertEquals("Example", subject.getName());
        assertEquals("Forest", subject.getBiome());
    }

    @Test
    void contentChancesAddUpToOne() {
        Area subject = areaFactory.createForest("Example");
        double totalChance = subject.getContentChances().values().stream().mapToDouble(Double::doubleValue).sum();

        assertEquals(1.0, subject.getChanceOfContent());
        assertEquals(1.0, totalChance, 1e-9);
        for (AreaContent content : AreaContent.values()) {
            assertNotNull(subject.getContentChances().get(content));
        }
    }
}
