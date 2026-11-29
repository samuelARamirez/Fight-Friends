package fightfriends.friends;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElephantTest {
    private final FriendFactory friendFactory = new FriendFactory();

    @Test
    void startsAtSpecifiedLevelWithScaledBaseStats() {
        Friend subject = friendFactory.createElephant("Leveled", 3);

        assertEquals("Leveled", subject.getName());
        assertEquals("Elephant", subject.getSpecies());
        assertEquals(3, subject.getLevel());
        assertEquals(0, subject.getExperiencePoints());
        assertEquals(300, subject.getExperiencePointsNeededToLevelUp());
        // level 3 stats are 120% of the level 1 stats
        assertEquals(180.0 * 1.2, subject.getHealth(), 1e-9);
        assertEquals(8.0 * 1.2, subject.getAttack(), 1e-9);
        assertEquals(2.0 * 1.2, subject.getSpeed(), 1e-9);
    }

    @Test
    void startsAtSpecifiedLevelWithScaledCustomStats() {
        Friend subject = friendFactory.createElephant("Custom", 125.5, 17.5, 6.5, 4);

        assertEquals("Custom", subject.getName());
        assertEquals("Elephant", subject.getSpecies());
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
        Friend subject = friendFactory.createElephant("Example", 100.0, 10.0, 5.0);

        assertEquals("Example", subject.getName());
        assertEquals("Elephant", subject.getSpecies());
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
        Friend subject = friendFactory.createElephant("Example");
        assertEquals("Example", subject.getName());
        assertEquals("Elephant", subject.getSpecies());
        assertEquals(180.0, subject.getHealth());
        assertEquals(8.0, subject.getAttack());
        assertEquals(2.0, subject.getSpeed());
    }

    @Test
    void changingOneFriendDoesNotChangeAnotherOrItsDefaults() {
        Friend subject = friendFactory.createElephant("First");
        Friend other = friendFactory.createElephant("Second");
        subject.setHealth(1.0);
        subject.setAttack(1.0);
        subject.setSpeed(1.0);
        assertEquals(180.0, other.getHealth());
        assertEquals(8.0, other.getAttack());
        assertEquals(2.0, other.getSpeed());
        assertEquals(180.0, friendFactory.createElephant("Third").getHealth());
    }
}
