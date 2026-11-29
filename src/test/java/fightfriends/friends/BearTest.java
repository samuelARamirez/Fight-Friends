package fightfriends.friends;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BearTest {
    private final FriendFactory friendFactory = new FriendFactory();

    @Test
    void startsAtSpecifiedLevelWithScaledBaseStats() {
        Friend subject = friendFactory.createBear("Leveled", 3);

        assertEquals("Leveled", subject.getName());
        assertEquals("Bear", subject.getSpecies());
        assertEquals(3, subject.getLevel());
        assertEquals(0, subject.getExperiencePoints());
        assertEquals(300, subject.getExperiencePointsNeededToLevelUp());
        // level 3 stats are 120% of the level 1 stats
        assertEquals(120.0 * 1.2, subject.getHealth(), 1e-9);
        assertEquals(12.0 * 1.2, subject.getAttack(), 1e-9);
        assertEquals(5.0 * 1.2, subject.getSpeed(), 1e-9);
    }

    @Test
    void startsAtSpecifiedLevelWithScaledCustomStats() {
        Friend subject = friendFactory.createBear("Custom", 125.5, 17.5, 6.5, 4);

        assertEquals("Custom", subject.getName());
        assertEquals("Bear", subject.getSpecies());
        assertEquals(4, subject.getLevel());
        assertEquals(0, subject.getExperiencePoints());
        assertEquals(400, subject.getExperiencePointsNeededToLevelUp());
        // custom stats are level 1 stats, so level 4 stats are 130% of them
        assertEquals(125.5 * 1.3, subject.getHealth(), 1e-9);
        assertEquals(17.5 * 1.3, subject.getAttack(), 1e-9);
        assertEquals(6.5 * 1.3, subject.getSpeed(), 1e-9);
    }

    @Test
    void preservesNameAndIdentifiesType() {
        Friend subject = friendFactory.createBear("Example", 100.0, 10.0, 5.0);

        assertEquals("Example", subject.getName());
        assertEquals("Bear", subject.getSpecies());
        assertEquals(100.0, subject.getHealth());
        assertEquals(10.0, subject.getAttack());
        assertEquals(5.0, subject.getSpeed());

        subject.setHealth(75.5);
        subject.setAttack(12.5);
        subject.setSpeed(8.5);
        assertEquals(75.5, subject.getHealth());
        assertEquals(12.5, subject.getAttack());
        assertEquals(8.5, subject.getSpeed());
    }
    @Test
    void startsWithAnimalBaseStats() {
        Friend subject = friendFactory.createBear("Example");
        assertEquals("Example", subject.getName());
        assertEquals("Bear", subject.getSpecies());
        assertEquals(120.0, subject.getHealth());
        assertEquals(12.0, subject.getAttack());
        assertEquals(5.0, subject.getSpeed());
    }

    @Test
    void changingOneFriendDoesNotChangeAnotherOrItsDefaults() {
        Friend subject = friendFactory.createBear("First");
        Friend other = friendFactory.createBear("Second");
        subject.setHealth(1.0);
        subject.setAttack(1.0);
        subject.setSpeed(1.0);
        assertEquals(120.0, other.getHealth());
        assertEquals(12.0, other.getAttack());
        assertEquals(5.0, other.getSpeed());
        assertEquals(120.0, friendFactory.createBear("Third").getHealth());
    }
}
