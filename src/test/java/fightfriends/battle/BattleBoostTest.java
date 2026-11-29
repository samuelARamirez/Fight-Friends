package fightfriends.battle;

import fightfriends.friends.Friend;
import fightfriends.friends.FriendFactory;
import fightfriends.strategy.NormalStrategy;
import fightfriends.strategy.RunStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BattleBoostTest {
    private final FriendFactory factory = new FriendFactory();

    @Test
    void boostedAttackLastsUntilTheBattleEnds() {
        Friend user = factory.createFox("Ember", 100, 10, 10);
        Friend enemy = factory.createWolf("Shadow", 30, 1, 10);
        user.boostAttackForNextBattle(50);
        Battle battle = new FixedBattle(user, enemy,
                List.of(new NormalStrategy(), new NormalStrategy()),
                List.of(new NormalStrategy(), new NormalStrategy()));

        battle.playTurn();
        // the boost still applies for the rest of this battle
        assertEquals(15, enemy.getHealth(), 1e-9);
        assertEquals(50, user.getAttackBoostPercent());

        battle.playTurn();
        assertTrue(battle.isBattleOver());
        assertEquals(0, enemy.getHealth(), 1e-9);
        assertEquals(0, user.getAttackBoostPercent());
    }

    @Test
    void boostsAreUsedUpEvenWhenSomeoneEscapes() {
        Friend user = factory.createFox("Ember", 100, 10, 10);
        Friend enemy = factory.createWolf("Shadow", 30, 1, 10);
        user.boostAttackForNextBattle(50);
        enemy.boostAttackForNextBattle(20);
        Battle battle = new FixedBattle(user, enemy,
                List.of(new RunStrategy(new FixedRandom(0.0))), List.of(new NormalStrategy()));

        battle.playTurn();

        assertTrue(battle.isDraw());
        assertEquals(0, user.getAttackBoostPercent());
        assertEquals(0, enemy.getAttackBoostPercent());
    }
}
