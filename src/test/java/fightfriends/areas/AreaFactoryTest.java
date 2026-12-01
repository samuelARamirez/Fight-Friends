package fightfriends.areas;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class AreaFactoryTest {
    @Test
    void choosesNamesFromEachBiomesList() {
        AreaFactory factory = new AreaFactory(new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        });
        List<Area> areas = List.of(factory.createForest(), factory.createDesert(),
                factory.createTundra(), factory.createVillage());
        assertEquals(List.of("Mosswood", "Sunscorch Basin", "Frostfang Reach", "Cloverbrook"),
                areas.stream().map(Area::getName).toList());
        assertEquals(List.of("Forest", "Desert", "Tundra", "Village"),
                areas.stream().map(Area::getBiome).toList());
    }

    @Test
    void usesRandomSelectionAndPreservesExplicitNames() {
        AreaFactory factory = new AreaFactory(new Random() {
            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        });
        assertEquals("Crooked Oak", factory.createForest().getName());
        assertEquals("Scorpion Ridge", factory.createDesert().getName());
        assertEquals("Shivering Flats", factory.createTundra().getName());
        assertEquals("Honeywell", factory.createVillage().getName());
        assertEquals("Home", factory.createVillage("Home").getName());
    }
}
