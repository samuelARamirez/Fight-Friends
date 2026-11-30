package fightfriends.friends;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FriendTest {
    private final FriendFactory friendFactory = new FriendFactory();

    private Friend create(String name) {
        return new Friend(name, 100.0, 10.0, 5.0) {
            @Override
            public String getSpecies() {
                return "Custom";
            }
        };
    }

    @Test
    void storesNameForCustomSubclasses() {
        Friend subject = create("Custom name");
        assertEquals("Custom name", subject.getName());
        assertEquals("Custom", subject.getSpecies());
    }

    @Test
    void storesInitialStats() {
        Friend subject = create("Custom");
        assertEquals(100.0, subject.getHealth());
        assertEquals(10.0, subject.getAttack());
        assertEquals(5.0, subject.getSpeed());
    }

    @Test
    void updatesStatsIndependently() {
        Friend subject = create("Custom");
        subject.setHealth(0.0);
        assertEquals(0.0, subject.getHealth());
        assertEquals(10.0, subject.getAttack());
        assertEquals(5.0, subject.getSpeed());

        subject.setAttack(15.5);
        assertEquals(0.0, subject.getHealth());
        assertEquals(15.5, subject.getAttack());
        assertEquals(5.0, subject.getSpeed());

        subject.setSpeed(8.5);
        assertEquals(0.0, subject.getHealth());
        assertEquals(15.5, subject.getAttack());
        assertEquals(8.5, subject.getSpeed());
    }

    @Test
    void acceptsNamesWithoutValidation() {
        assertEquals("", create("").getName());
        assertNull(create(null).getName());
    }

    @Test
    void testLevelingUp() {
        Friend bear = friendFactory.createBear("Bear");
        assertEquals(0, bear.getExperiencePoints());
        assertEquals(1, bear.getLevel());
        //bear is level 1, so it needs 100 exp to level up
        assertEquals(100, bear.getExperiencePointsNeededToLevelUp());
        assertFalse(bear.canLevelUp());

        bear.gainExp(120);
        assertEquals(120, bear.getExperiencePoints());
        assertTrue(bear.canLevelUp());
        bear.levelUp();
        assertEquals(2, bear.getLevel());
        assertEquals(20, bear.getExperiencePoints());

        //bear is level 2, so it needs 200 exp to level up
        assertEquals(200, bear.getExperiencePointsNeededToLevelUp());
        assertFalse(bear.canLevelUp());
    }

    @Test
    void levelingUpGrowsStatsLinearly() {
        Friend bear = friendFactory.createBear("Bear", 100, 10, 5);
        bear.gainExp(100);
        bear.levelUp();

        assertEquals(110, bear.getHealth(), 1e-9);
        assertEquals(11, bear.getAttack(), 1e-9);
        assertEquals(5.5, bear.getSpeed(), 1e-9);

        // leveling up from 2 to 3 lands on the same stats as starting at level 3
        bear.gainExp(200);
        bear.levelUp();
        Friend levelThree = friendFactory.createBear("Bear", 100, 10, 5, 3);
        assertEquals(levelThree.getHealth(), bear.getHealth(), 1e-9);
        assertEquals(levelThree.getAttack(), bear.getAttack(), 1e-9);
        assertEquals(levelThree.getSpeed(), bear.getSpeed(), 1e-9);
    }

    @Test
    void levelingUpKeepsDamageProportional() {
        Friend hurt = friendFactory.createBear("Hurt", 100, 10, 5);
        hurt.setHealth(50);
        hurt.gainExp(100);
        hurt.levelUp();
        assertEquals(55, hurt.getHealth(), 1e-9);

        Friend knockedOut = friendFactory.createBear("Out", 100, 10, 5);
        knockedOut.setHealth(0);
        knockedOut.gainExp(100);
        knockedOut.levelUp();
        assertEquals(0, knockedOut.getHealth());
    }

    @Test
    void constructorRejectsLevelLessThan1() {
        assertThrows(IllegalArgumentException.class, () -> friendFactory.createBear("bear",10.0, 10.0, 10.0, 0));
    }

    @Test
    void cannotLevelUpWithoutEnoughExperience() {
        Friend bear = friendFactory.createBear("Bear");

        assertThrows(IllegalStateException.class, bear::levelUp);

        assertEquals(1, bear.getLevel());
        assertEquals(0, bear.getExperiencePoints());
    }

    @Test
    void rejectsNegativeExperience() {
        Friend bear = friendFactory.createBear("Bear");

        assertThrows(IllegalArgumentException.class, () -> bear.gainExp(-1));

        assertEquals(0, bear.getExperiencePoints());
    }

    @Test void testPowerNumber() {
        Friend bear = friendFactory.createBear("Bear");
        double calculatedPower = bear.getAttack() + bear.getHealth() + bear.getSpeed();
        assertEquals(calculatedPower, bear.getPower());
    }

    @Test
    void factoryCreatesRandomFriends() {
        for (int i = 0; i < 20; i++) {
            Friend subject = friendFactory.createFriend();
            assertTrue(List.of("Bear", "Elephant", "Fox", "Wolf").contains(subject.getSpecies()));
            assertNotNull(subject.getName());
            assertEquals(1, subject.getLevel());
        }
    }

    @Test
    void factoryCreatesRandomFriendsAtALevel() {
        assertEquals(5, friendFactory.createFriend(5).getLevel());
    }

    @Test
    void maxHealthStartsFullAndGrowsWithLevel() {
        Friend bear = friendFactory.createBear("Bear", 100, 10, 5, 3);
        assertEquals(120, bear.getMaxHealth(), 1e-9);
        assertEquals(bear.getMaxHealth(), bear.getHealth());

        bear.setHealth(0);
        bear.gainExp(300);
        bear.levelUp();
        assertEquals(130, bear.getMaxHealth(), 1e-9);
        assertEquals(0, bear.getHealth());
    }

    @Test
    void healingRevivesButNeverGoesOverMaxHealth() {
        Friend bear = friendFactory.createBear("Bear", 100, 10, 5);
        bear.setHealth(0);
        bear.heal(30);
        assertEquals(30, bear.getHealth());
        bear.heal(500);
        assertEquals(100, bear.getHealth());
        assertThrows(IllegalArgumentException.class, () -> bear.heal(-1));
    }

    @Test
    void attackBoostsAddUpUntilCleared() {
        Friend bear = friendFactory.createBear("Bear", 100, 10, 5);
        assertEquals(10, bear.getBattleAttack());

        bear.boostAttackForNextBattle(20);
        bear.boostAttackForNextBattle(30);
        assertEquals(50, bear.getAttackBoostPercent());
        assertEquals(15, bear.getBattleAttack(), 1e-9);
        // the base attack is untouched
        assertEquals(10, bear.getAttack());

        bear.clearAttackBoost();
        assertEquals(10, bear.getBattleAttack());
        assertThrows(IllegalArgumentException.class, () -> bear.boostAttackForNextBattle(-1));
    }

    @Test
    void descriptionIncludesSpeciesLevelAndHealth() {
        Friend fox = friendFactory.createFox("Ember", 100, 10, 10, 2);
        fox.setHealth(40);
        assertEquals("Ember (Fox, level 2, health 40.0/110.0)", fox.toString());
    }
}
