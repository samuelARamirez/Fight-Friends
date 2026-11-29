package fightfriends;

import fightfriends.areas.Area;
import fightfriends.move.MoveProvider;
import fightfriends.move.RandomMoveProvider;
import fightfriends.purchase.BuyEverythingProvider;
import fightfriends.purchase.PurchaseProvider;
import fightfriends.artifacts.FriendPotion;
import fightfriends.battle.Battle;
import fightfriends.battle.ChoiceProvider;
import fightfriends.battle.RandomChoiceProvider;
import fightfriends.characters.Character;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import fightfriends.observers.ConsoleObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;


/** Entry point for Fight Friends. Add game setup and orchestration here. */
public class FightFriends {
    private static final Logger logger = LoggerFactory.getLogger(FightFriends.class);
    private static final int DEFAULT_MAX_TURNS = 100;
    //TODO tune battle rewards and penalties
    private static final double GOLD_REWARD_PER_ENEMY_LEVEL = 10.0;
    private static final double HP_LOST_PER_ENEMY_LEVEL = 0.5;
    private static final int EXP_PER_ENEMY_LEVEL = 20;
    private static final int WIN_EXP_MULTIPLIER = 2;
    private static final double HEALING_THRESHOLD = 0.5;

    private final World world;
    private final MoveProvider moves;
    private final PurchaseProvider purchases;
    private final ChoiceProvider battleChoices;
    private final ChoiceProvider enemyChoices;
    private final int maxTurns;
    private int turnCount = 0;

    public FightFriends(World world){
        this(world, new RandomMoveProvider(new Random()), new RandomChoiceProvider(new Random()), DEFAULT_MAX_TURNS);
    }

    public FightFriends(World world, MoveProvider moves, ChoiceProvider battleChoices, int maxTurns){
        this(world, moves, new BuyEverythingProvider(), battleChoices, new RandomChoiceProvider(new Random()), maxTurns);
    }

    public FightFriends(World world, MoveProvider moves, PurchaseProvider purchases,
                        ChoiceProvider battleChoices, ChoiceProvider enemyChoices, int maxTurns){
        this.world = world;
        this.moves = moves;
        this.purchases = purchases;
        this.battleChoices = battleChoices;
        this.enemyChoices = enemyChoices;
        this.maxTurns = maxTurns;
    }

    public void play(){
        logger.info("{} starts in {}", world.getPlayer().getName(), world.getPlayerArea().getName());
        exploreCurrentArea();
        while (playerIsAlive() && !isGameOver()) {
            playTurn();
        }
        logger.info("Game over after {} turns", turnCount);
    }

    private void playTurn(){
        turnCount++;
        World.Position destination = moves.chooseMove(world);
        if (world.movePlayer(destination.xPos(), destination.yPos())) {
            logger.info("{} moved to {}", world.getPlayer().getName(), world.getPlayerArea().getName());
            exploreCurrentArea();
        } else {
            logger.info("{} could not move to ({}, {})", world.getPlayer().getName(),
                    destination.xPos(), destination.yPos());
        }
    }

    private void exploreCurrentArea(){
        pickupCollectibles();
        healFriends();
        meetCharacters();
    }

    // Any friend under half health gets potions until it is back to half or the potions run out.
    private void healFriends(){
        Player player = world.getPlayer();
        for (Friend friend : player.getFriends()) {
            while (friend.getHealth() < friend.getMaxHealth() * HEALING_THRESHOLD) {
                List<FriendPotion> potions = player.getBackpack().getFriendPotionList();
                if (potions.isEmpty() || !player.usePotion(potions.getFirst(), friend)) {
                    return;
                }
                logger.info("{} used {} on {}; health is now {}", player.getName(), potions.getFirst().getName(),
                        friend.getName(), formatHealth(friend.getHealth()));
            }
        }
    }

    private void pickupCollectibles(){
        Area area = world.getPlayerArea();
        for (Collectible item : area.getCollectibles()) {
            if (world.pickup(item)) {
                logger.info("{} picked up {}", world.getPlayer().getName(), item);
            } else {
                logger.info("{} could not pick up {}", world.getPlayer().getName(), item);
            }
        }
    }

    private void meetCharacters(){
        Player player = world.getPlayer();
        for (Character character : world.getCharactersAt(world.findLocationOf(player))) {
            if (character.isPlayer()) {
                continue;
            }
            if (character.isMerchant()) {
                visitMerchant(Merchant.class.cast(character));
            } else if (character.isTrainer()) {
                battleTrainer(Trainer.class.cast(character));
            }
            // a new potion or a hurt friend can come out of any meeting
            healFriends();
        }
    }

    private void visitMerchant(Merchant merchant){
        Player player = world.getPlayer();
        logger.info("{} met the merchant {}", player.getName(), merchant.getName());
        for (Collectible item : purchases.chooseItemsToBuy(merchant, player)) {
            if (player.purchaseItem(merchant, item.getName())) {
                logger.info("{} bought {} from {}", player.getName(), item, merchant.getName());
            }
        }
    }

    private void battleTrainer(Trainer trainer){
        Player player = world.getPlayer();
        Friend userFriend = findHealthyFriend(player);
        Friend enemyFriend = findHealthyFriend(trainer);
        if (userFriend == null || enemyFriend == null) {
            logger.info("{} met the trainer {}, but there was no battle", player.getName(), trainer.getName());
            return;
        }
        logger.info("{} challenged {} to a battle", player.getName(), trainer.getName());
        Battle battle = new Battle(userFriend, enemyFriend, battleChoices, enemyChoices);
        battle.attach(new ConsoleObserver());
        while (!battle.isBattleOver()) {
            battle.playTurn();
        }
        settleBattle(battle, trainer);
    }

    // Winning pays gold and losing costs player health, both scaled by the enemy friend's level.
    private void settleBattle(Battle battle, Trainer trainer){
        Player player = world.getPlayer();
        int enemyLevel = battle.getEnemyFriend().getLevel();
        boolean playerWon = !battle.isDraw() && battle.getUserFriend().getHealth() > 0;
        awardExperience(battle.getUserFriend(), enemyLevel, playerWon);
        if (battle.isDraw()) {
            logger.info("{} and {} fought to a draw", player.getName(), trainer.getName());
        } else if (playerWon) {
            double reward = GOLD_REWARD_PER_ENEMY_LEVEL * enemyLevel;
            player.earnMoney(reward);
            logger.info("{} beat {} and earned {} gold", player.getName(), trainer.getName(), formatGold(reward));
        } else {
            double healthLost = HP_LOST_PER_ENEMY_LEVEL * enemyLevel;
            player.loseHealth(healthLost);
            logger.info("{} lost to {} and lost {} health", player.getName(), trainer.getName(), formatHealth(healthLost));
        }
    }

    // Every fight earns experience, winning earns more, and the friend levels up as many times as it can.
    private void awardExperience(Friend friend, int enemyLevel, boolean won){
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

    private Friend findHealthyFriend(Trainer trainer){
        for (Friend friend : trainer.getFriends()) {
            if (friend.getHealth() > 0) {
                return friend;
            }
        }
        return null;
    }

    //TODO: add a win condition (e.g. beat every trainer) once we decide what it is
    public boolean isGameOver(){
        return turnCount >= maxTurns;
    }

    public int getTurnCount(){
        return turnCount;
    }

    private static String formatHealth(double health){
        return String.format("%.1f", health);
    }

    private static String formatGold(double gold){
        return String.format("$%.2f", gold);
    }

    public boolean playerIsAlive(){
        return world.getPlayer() != null && world.getPlayer().isAlive();
    }

}
