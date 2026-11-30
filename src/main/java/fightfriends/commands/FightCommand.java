package fightfriends.commands;

import fightfriends.World;
import fightfriends.battle.Battle;
import fightfriends.battle.ChoiceProvider;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import fightfriends.observers.ConsoleObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Battles a trainer's first healthy friend with the player's first healthy friend. */
public class FightCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(FightCommand.class);
    //TODO tune battle rewards and penalties
    private static final double GOLD_REWARD_PER_ENEMY_LEVEL = 10.0;
    private static final double HP_LOST_PER_ENEMY_LEVEL = 0.5;
    private static final int EXP_PER_ENEMY_LEVEL = 20;
    private static final int WIN_EXP_MULTIPLIER = 2;

    private final Trainer opponent;
    private final ChoiceProvider battleChoices;
    private final ChoiceProvider enemyChoices;

    public FightCommand(Player myself, World world, Trainer opponent,
                        ChoiceProvider battleChoices, ChoiceProvider enemyChoices) {
        super(CommandType.FIGHT, myself, world);
        this.opponent = opponent;
        this.battleChoices = battleChoices;
        this.enemyChoices = enemyChoices;
    }

    @Override
    public String optionString() {
        return opponent.getName();
    }

    @Override
    public boolean execute() {
        Friend userFriend = findHealthyFriend(myself);
        Friend enemyFriend = findHealthyFriend(opponent);
        if (userFriend == null || enemyFriend == null) {
            logger.info("{} met the trainer {}, but there was no battle", myself.getName(), opponent.getName());
            return false;
        }
        logger.info("{} challenged {} to a battle", myself.getName(), opponent.getName());
        Battle battle = new Battle(userFriend, enemyFriend, battleChoices, enemyChoices);
        battle.attach(new ConsoleObserver());
        while (!battle.isBattleOver()) {
            battle.playTurn();
        }
        settleBattle(battle);
        return true;
    }

    // Winning pays gold and losing costs player health, both scaled by the enemy friend's level.
    private void settleBattle(Battle battle) {
        int enemyLevel = battle.getEnemyFriend().getLevel();
        boolean playerWon = !battle.isDraw() && battle.getUserFriend().getHealth() > 0;
        awardExperience(battle.getUserFriend(), enemyLevel, playerWon);
        if (battle.isDraw()) {
            logger.info("{} and {} fought to a draw", myself.getName(), opponent.getName());
        } else if (playerWon) {
            double reward = GOLD_REWARD_PER_ENEMY_LEVEL * enemyLevel;
            myself.earnMoney(reward);
            logger.info("{} beat {} and earned {} gold", myself.getName(), opponent.getName(), formatGold(reward));
        } else {
            double healthLost = HP_LOST_PER_ENEMY_LEVEL * enemyLevel;
            myself.loseHealth(healthLost);
            logger.info("{} lost to {} and lost {} health", myself.getName(), opponent.getName(),
                    formatHealth(healthLost));
        }
    }

    // Every fight earns experience, winning earns more, and the friend levels up as many times as it can.
    private void awardExperience(Friend friend, int enemyLevel, boolean won) {
        int experience = EXP_PER_ENEMY_LEVEL * enemyLevel;
        if (won) {
            experience *= WIN_EXP_MULTIPLIER;
        }
        friend.gainExp(experience);
        logger.info("{} gained {} experience", friend.getName(), experience);
        while (friend.canLevelUp()) {
            friend.levelUp();
            logger.info("{} grew to level {}", friend.getName(), friend.getLevel());
        }
    }

    private Friend findHealthyFriend(Trainer trainer) {
        for (Friend friend : trainer.getFriends()) {
            if (friend.getHealth() > 0) {
                return friend;
            }
        }
        return null;
    }
}
