package fightfriends.areas;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AreaTest {
    private Area create(String name) {
        return create(name, Map.of());
    }

    private Area create(String name, Map<AreaContent, Double> contentChances) {
        return new Area(name) {
            @Override
            public String getBiome() {
                return "Custom";
            }

            @Override
            public Map<AreaContent, Double> getContentChances() {
                return contentChances;
            }
        };
    }

    @Test
    void storesNameForCustomSubclasses() {
        Area subject = create("Custom name");
        assertEquals("Custom name", subject.getName());
        assertEquals("Custom", subject.getBiome());
    }

    @Test
    void acceptsNamesWithoutValidation() {
        assertEquals("", create("").getName());
        assertNull(create(null).getName());
    }

    @Test
    void contentIsGuaranteedByDefault() {
        assertEquals(1.0, create("Custom").getChanceOfContent());
    }

    @Test
    void choosesContentByAddingUpChancesInOrder() {
        Area subject = create("Custom", Map.of(AreaContent.GOLD, .5, AreaContent.FRIEND, .49));
        assertEquals(AreaContent.GOLD, subject.chooseContent(0));
        assertEquals(AreaContent.GOLD, subject.chooseContent(.49));
        assertEquals(AreaContent.FRIEND, subject.chooseContent(.5));
        // chances that fall short of 1 give the leftover rolls to the last possible content
        assertEquals(AreaContent.FRIEND, subject.chooseContent(.995));
    }

    @Test
    void choosesNothingWithoutContentChances() {
        assertNull(create("Custom").chooseContent(0));
    }
}
