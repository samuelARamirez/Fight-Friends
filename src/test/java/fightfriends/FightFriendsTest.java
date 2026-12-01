package fightfriends;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import fightfriends.areas.Area;
import fightfriends.areas.AreaFactory;
import fightfriends.artifacts.ArtifactFactory;
import fightfriends.artifacts.FriendPotion;
import fightfriends.battle.ChoiceProvider;
import fightfriends.battle.RandomChoiceProvider;
import fightfriends.commands.AutomaticCommandProvider;
import fightfriends.commands.CommandFactory;
import fightfriends.characters.Character;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import fightfriends.friends.FriendFactory;
import fightfriends.move.MoveProvider;
import fightfriends.move.RandomMoveProvider;
import fightfriends.purchase.BuyEverythingProvider;
import fightfriends.strategy.NormalStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FightFriendsTest {
    private static final int WORLD_SIZE = FightFriends.WORLD_SIZE;
    private static final int VILLAGE_X = FightFriends.VILLAGE_X;
    private static final int VILLAGE_Y = FightFriends.VILLAGE_Y;
    private static final int MAX_TURNS = 200;
    private static final int MAX_NUM_FRIENDS = 3;
    private static final long SEED = 42;

    private final CharacterFactory characterFactory = new CharacterFactory();
    private final AreaFactory areaFactory = new AreaFactory();
    private final ArtifactFactory artifactFactory = new ArtifactFactory();
    private final FriendFactory friendFactory = new FriendFactory();
    private final Logger gameLogger = (Logger) LoggerFactory.getLogger("fightfriends");
    private final MoveProvider moveEast = world -> new World.Position(1, 0);
    private final ChoiceProvider alwaysNormal = (battle, friend) -> new NormalStrategy();
    private ListAppender<ILoggingEvent> gameLogs;

    @BeforeEach
    void captureGameLogs() {
        gameLogs = new ListAppender<>();
        gameLogs.start();
        gameLogger.addAppender(gameLogs);
    }

    @AfterEach
    void stopCapturingGameLogs() {
        gameLogger.detachAppender(gameLogs);
    }

    private List<String> loggedMessages() {
        return gameLogs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    /** The same 10 x 10 world the terminal game uses, with the home village in the center. */
    private World buildGameWorld(Player player, long seed) {
        return FightFriends.buildWorld(player, new Random(seed));
    }

    /** Two forests side by side with the player starting in the west one. */
    private World.Builder twoForests(Player player) {
        return new World.Builder().createGridOfAreas(1, 2, List.of(
                areaFactory.createForest("Home"), areaFactory.createForest("East")))
                .addPlayer(player);
    }

    /** An automatic player that moves with the given moves, buys everything, and has both sides fight normally. */
    private AutomaticCommandProvider automaticPlayer(MoveProvider moves) {
        return new AutomaticCommandProvider(moves, new BuyEverythingProvider(), new CommandFactory(alwaysNormal, alwaysNormal));
    }

    /**
     * A game where every choice is scripted and the player always tries to move east.
     * Each turn the player acts in its current area and then moves, so turn 1 happens in the
     * starting area and turn 2 happens in the east area.
     */
    private FightFriends scriptedGame(World world, int maxTurns) {
        return new FightFriends(world, automaticPlayer(moveEast), maxTurns);
    }

    private FriendPotion potion(double healPercent) {
        return potion(healPercent, 0);
    }

    private FriendPotion potion(double healPercent, double strengthBoostPercent) {
        return (FriendPotion) artifactFactory.createPotion("Water of Life", healPercent, strengthBoostPercent);
    }

    private boolean hasSomething(World world, int x, int y) {
        return !world.getAreaAt(x, y).getCollectibles().isEmpty() || !world.getCharactersAt(x, y).isEmpty();
    }

    @Test
    void testPlayGame() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        double startingHealth = player.getHealthPoints();
        World world = buildGameWorld(player, SEED);
        FightFriends game = new FightFriends(world, new AutomaticCommandProvider(new RandomMoveProvider(new Random(SEED)),
                new BuyEverythingProvider(), new CommandFactory(new RandomChoiceProvider(new Random(SEED)),
                new RandomChoiceProvider(new Random(SEED)))), MAX_TURNS);

        game.play();

        // the loop only stops once the game is over or the player is out
        assertTrue(game.isGameOver() || !game.playerIsAlive());
        assertTrue(game.getTurnCount() <= MAX_TURNS);

        // the player is still somewhere inside the world and actually explored it
        assertNotNull(world.getPlayerArea());
        assertTrue(player.getVisitedAreas().size() > 1);
        assertTrue(player.getVisitedAreas().size() <= game.getTurnCount() + 1);
        assertTrue(player.getVisitedAreas().contains(world.getPlayerArea()));

        // gold can always be picked up, so the player never leaves any behind
        // (the area the player just moved into on the last turn has not been explored yet)
        for (Area area : player.getVisitedAreas()) {
            if (area == world.getPlayerArea()) {
                continue;
            }
            assertTrue(area.getCollectibles().stream().noneMatch(Gold.class::isInstance),
                    "Gold was left behind in " + area.getName());
        }

        // purchases never overdraw the player and health stays in range
        assertTrue(player.getGoldBalance() >= 0);
        assertTrue(player.getHealthPoints() >= 0 && player.getHealthPoints() <= startingHealth);

        // inventories never overflow, no matter how much was found
        assertTrue(player.getBackpack().getNumItemsInBackpack() <= player.getBackpack().getCapacity());
        assertTrue(player.getFriends().size() <= MAX_NUM_FRIENDS);

        // friends level up as soon as they have enough experience
        for (Friend friend : player.getFriends()) {
            assertFalse(friend.canLevelUp(), friend.getName() + " has unspent experience");
        }

        // no friend is left under half health while there is still a potion to use
        boolean hasPotion = !player.getBackpack().getFriendPotionList().isEmpty();
        for (Friend friend : player.getFriends()) {
            assertFalse(hasPotion && friend.getHealth() < friend.getMaxHealth() / 2,
                    friend.getName() + " needed a potion");
        }

        // the village residents stay put
        List<Character> villagers = world.getCharactersAt(VILLAGE_X, VILLAGE_Y);
        assertTrue(villagers.stream().anyMatch(Character::isMerchant));
        assertTrue(villagers.stream().anyMatch(villager -> villager.isTrainer() && !villager.isPlayer()));

        // the game reports its start and end
        List<String> messages = loggedMessages();
        assertEquals("Sam starts in Home Village", messages.getFirst());
        assertEquals("Game over after " + game.getTurnCount() + " turns", messages.getLast());
    }

    @Test
    void gameWorldIsTenByTenWithVillageInTheCenter() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = buildGameWorld(player, SEED);

        assertEquals(WORLD_SIZE * WORLD_SIZE, world.getAreas().size());
        assertEquals("Village", world.getAreaAt(VILLAGE_X, VILLAGE_Y).getBiome());
        assertEquals(new World.Position(VILLAGE_X, VILLAGE_Y), world.findLocationOf(player));
        List<Character> villagers = world.getCharactersAt(VILLAGE_X, VILLAGE_Y);
        assertEquals(3, villagers.size());
        assertEquals(1, villagers.stream().filter(Character::isMerchant).count());
        assertEquals(1, villagers.stream().filter(villager -> villager.isTrainer() && !villager.isPlayer()).count());
        assertEquals(1, world.getAreas().stream().filter(area -> area.getBiome().equals("Village")).count());
    }

    @Test
    void everyAreaExceptDesertsHasSomething() {
        for (long seed = 0; seed < 10; seed++) {
            World world = buildGameWorld((Player) characterFactory.createPlayer("Sam"), seed);
            for (int y = 0; y < WORLD_SIZE; y++) {
                for (int x = 0; x < WORLD_SIZE; x++) {
                    if (!world.getAreaAt(x, y).getBiome().equals("Desert")) {
                        assertTrue(hasSomething(world, x, y), world.getAreaAt(x, y).getName() + " is empty");
                    }
                }
            }
        }
    }

    @Test
    void desertsAreOnlySometimesOccupied() {
        int deserts = 0;
        int occupiedDeserts = 0;
        for (long seed = 0; seed < 10; seed++) {
            World world = buildGameWorld((Player) characterFactory.createPlayer("Sam"), seed);
            for (int y = 0; y < WORLD_SIZE; y++) {
                for (int x = 0; x < WORLD_SIZE; x++) {
                    if (world.getAreaAt(x, y).getBiome().equals("Desert")) {
                        deserts++;
                        if (hasSomething(world, x, y)) {
                            occupiedDeserts++;
                        }
                    }
                }
            }
        }
        // roughly 330 deserts at a 50% chance, so this range is very generous
        double occupiedRatio = (double) occupiedDeserts / deserts;
        assertTrue(occupiedRatio > .35 && occupiedRatio < .65, "Occupied desert ratio was " + occupiedRatio);
    }

    @Test
    void picksUpEverythingInStartingAreaBeforeMoving() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        double startingGold = player.getGoldBalance();
        World world = twoForests(player).addCollectibleAtXY(0, 0, artifactFactory.createGold("Gold", 25)).build();
        FightFriends game = scriptedGame(world, 1);

        game.play();

        assertEquals(1, game.getTurnCount());
        assertEquals(new World.Position(1, 0), world.findLocationOf(player));
        assertEquals(startingGold + 25, player.getGoldBalance());
        assertTrue(world.getAreaAt(0, 0).getCollectibles().isEmpty());
    }

    @Test
    void movingPicksUpItemsInTheNewArea() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Friend fox = friendFactory.createFox("Ember");
        World world = twoForests(player).addCollectibleAtXY(1, 0, fox).build();
        FightFriends game = scriptedGame(world, 2);

        game.play();

        assertEquals(2, game.getTurnCount());
        assertTrue(game.isGameOver());
        assertEquals(new World.Position(1, 0), world.findLocationOf(player));
        assertEquals(List.of(fox), player.getFriends());
        assertTrue(world.getAreaAt(1, 0).getCollectibles().isEmpty());
        assertTrue(loggedMessages().contains("Sam moved to East"));
    }

    @Test
    void itemsThatDoNotFitAreLeftBehind() {
        Player player = new Player("Sam", 10, new ArrayList<>(), MAX_NUM_FRIENDS, new Backpack(new ArrayList<>(), 0), 0);
        World world = twoForests(player).addCollectibleAtXY(0, 0, artifactFactory.createFood("apple", 1)).build();
        FightFriends game = scriptedGame(world, 1);

        game.play();

        assertEquals(1, world.getAreaAt(0, 0).getCollectibles().size());
        assertTrue(loggedMessages().stream().anyMatch(message -> message.startsWith("Sam could not pick up apple")));
    }

    @Test
    void blockedMoveStillUsesUpATurn() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = twoForests(player).build();
        FightFriends game = new FightFriends(world, automaticPlayer(current -> new World.Position(5, 5)), 1);

        game.play();

        assertEquals(1, game.getTurnCount());
        assertEquals(new World.Position(0, 0), world.findLocationOf(player));
        assertTrue(loggedMessages().contains("Sam could not move to (5, 5)"));
    }

    @Test
    void winningABattlePaysGoldForTheEnemyLevel() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Friend fainted = friendFactory.createBear("Bruno", 0, 10, 10);
        player.addFriend(fainted);
        Friend fox = friendFactory.createFox("Ember", 100, 50, 10);
        player.addFriend(fox);
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createWolf("Shadow", 10, 1, 10, 3));
        double startingGold = player.getGoldBalance();
        double startingHealth = player.getHealthPoints();
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();

        scriptedGame(world, 2).play();

        assertTrue(loggedMessages().contains("Sam challenged Rival to a battle"));
        assertTrue(loggedMessages().contains("Sam beat Rival and earned $30.00 gold"));
        assertEquals(startingGold + 30, player.getGoldBalance());
        assertEquals(startingHealth, player.getHealthPoints());
        // the knocked out friend sat the battle out
        assertEquals(0, fainted.getHealth());
        assertEquals(0, fainted.getExperiencePoints());
        // winning against a level 3 friend is worth 20 * 3 * 2 = 120 experience, enough for one level
        assertTrue(loggedMessages().contains("Ember gained 120 experience"));
        assertTrue(loggedMessages().contains("Ember grew to level 2"));
        assertEquals(2, fox.getLevel());
        assertEquals(20, fox.getExperiencePoints());
    }

    @Test
    void losingABattleCostsHealthForTheEnemyLevel() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Friend fox = friendFactory.createFox("Ember", 1, 1, 10);
        player.addFriend(fox);
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createBear("Bruno", 100, 12, 5, 4));
        double startingGold = player.getGoldBalance();
        double startingHealth = player.getHealthPoints();
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();

        scriptedGame(world, 2).play();

        assertTrue(loggedMessages().contains("Sam lost to Rival and lost 2.0 health"));
        assertEquals(startingHealth - 2, player.getHealthPoints());
        assertEquals(startingGold, player.getGoldBalance());
        // losing still earns experience for fighting: 20 * 4 = 80
        assertEquals(80, fox.getExperiencePoints());
        assertEquals(1, fox.getLevel());
    }

    @Test
    void drawsChangeNothing() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Friend fox = friendFactory.createFox("Ember", 10, 10, 10);
        player.addFriend(fox);
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createWolf("Shadow", 10, 10, 10));
        double startingGold = player.getGoldBalance();
        double startingHealth = player.getHealthPoints();
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();

        scriptedGame(world, 2).play();

        assertTrue(loggedMessages().contains("Sam and Rival fought to a draw"));
        assertEquals(startingHealth, player.getHealthPoints());
        assertEquals(startingGold, player.getGoldBalance());
        assertEquals(20, fox.getExperiencePoints());
    }

    @Test
    void losingEnoughBattlesEndsTheGameEarly() {
        Player player = new Player("Sam", 1, new ArrayList<>(), MAX_NUM_FRIENDS, new Backpack(), 0);
        player.addFriend(friendFactory.createFox("Ember", 1, 1, 10));
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createBear("Bruno", 100, 12, 5, 10));
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();
        FightFriends game = scriptedGame(world, MAX_TURNS);

        game.play();

        // the player was knocked out partway through turn 2, so the game ended right there
        assertFalse(game.playerIsAlive());
        assertEquals(2, game.getTurnCount());
    }

    @Test
    void noBattleWhenEitherSideHasNoHealthyFriends() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createWolf("Shadow"));
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();
        FightFriends game = scriptedGame(world, 2);

        game.play();

        assertTrue(loggedMessages().contains("Sam met the trainer Rival, but there was no battle"));
        assertFalse(loggedMessages().contains("Sam challenged Rival to a battle"));
    }

    @Test
    void buysEverythingItCanAffordFromMerchants() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        double startingGold = player.getGoldBalance();
        Collectible apple = artifactFactory.createFood("apple", 1);
        Collectible elixir = artifactFactory.createPotion("Magic Elixir", 5, 5);
        Map<Collectible, Double> itemsForSale = new HashMap<>(Map.of(apple, 2.0, elixir, startingGold + 1));
        Merchant merchant = (Merchant) characterFactory.createMerchant("Marv", itemsForSale);
        World world = twoForests(player).addCharacterAtXY(1, 0, merchant).build();

        scriptedGame(world, 2).play();

        assertTrue(loggedMessages().stream().anyMatch(message -> message.startsWith("Sam bought apple")));
        assertEquals(List.of(apple), player.getBackpack().getItems());
        assertEquals(startingGold - 2, player.getGoldBalance());
        assertEquals(List.of(elixir), merchant.viewItemsForSale());
    }

    @Test
    void usesPotionsOnFriendsUnderHalfHealthUntilTheyAreBackAtHalf() {
        Friend fox = friendFactory.createFox("Ember", 100, 10, 10);
        fox.setHealth(40);
        Player player = new Player("Sam", 10, new ArrayList<>(List.of(fox)), MAX_NUM_FRIENDS,
                new Backpack(new ArrayList<>(List.of(potion(5), potion(5), potion(5))), 5), 0);
        World world = twoForests(player).build();

        scriptedGame(world, 1).play();

        assertEquals(50, fox.getHealth());
        assertEquals(1, player.getBackpack().getFriendPotionList().size());
        assertTrue(loggedMessages().contains("Sam used Water of Life on Ember; health is now 45.0"));
    }

    @Test
    void leavesFriendsAtHalfHealthAlone() {
        Friend fox = friendFactory.createFox("Ember", 100, 10, 10);
        fox.setHealth(50);
        Player player = new Player("Sam", 10, new ArrayList<>(List.of(fox)), MAX_NUM_FRIENDS,
                new Backpack(new ArrayList<>(List.of(potion(5))), 5), 0);
        World world = twoForests(player).build();

        scriptedGame(world, 1).play();

        assertEquals(50, fox.getHealth());
        assertEquals(1, player.getBackpack().getFriendPotionList().size());
    }

    @Test
    void healsWithAPotionPickedUpInTheArea() {
        Friend fox = friendFactory.createFox("Ember", 100, 10, 10);
        fox.setHealth(10);
        Player player = (Player) characterFactory.createPlayer("Sam");
        player.addFriend(fox);
        World world = twoForests(player).addCollectibleAtXY(0, 0, potion(30)).build();

        scriptedGame(world, 1).play();

        // still under half, but there are no potions left to use
        assertEquals(40, fox.getHealth());
        assertTrue(player.getBackpack().getFriendPotionList().isEmpty());
    }

    @Test
    void revivesAFriendKnockedOutInABattle() {
        Friend fox = friendFactory.createFox("Ember", 1, 1, 10);
        Player player = new Player("Sam", 10, new ArrayList<>(List.of(fox)), MAX_NUM_FRIENDS,
                new Backpack(new ArrayList<>(List.of(potion(40))), 5), 0);
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createBear("Bruno", 100, 12, 5, 4));
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();

        scriptedGame(world, 2).play();

        assertTrue(loggedMessages().contains("Sam lost to Rival and lost 2.0 health"));
        // potions heal a percent of max health: 40% of 1
        assertEquals(0.4, fox.getHealth(), 1e-9);
        assertTrue(player.getBackpack().getFriendPotionList().isEmpty());
    }

    @Test
    void potionStrengthBoostsAttackForTheNextBattleOnly() {
        Friend fox = friendFactory.createFox("Ember", 100, 10, 10);
        fox.setHealth(40);
        Player player = new Player("Sam", 10, new ArrayList<>(List.of(fox)), MAX_NUM_FRIENDS,
                new Backpack(new ArrayList<>(List.of(potion(20, 50))), 5), 0);
        Trainer rival = (Trainer) characterFactory.createTrainer("Rival");
        rival.addFriend(friendFactory.createWolf("Shadow", 15, 1, 10));
        World world = twoForests(player).addCharacterAtXY(1, 0, rival).build();

        scriptedGame(world, 2).play();

        // healed 20% to 60, then the boosted attack of 15 knocked out the wolf in one hit, so only 1 damage was taken
        assertTrue(loggedMessages().contains("Sam beat Rival and earned $10.00 gold"));
        assertEquals(59, fox.getHealth(), 1e-9);
        assertEquals(0, fox.getAttackBoostPercent());
        assertEquals(10, fox.getBattleAttack());
    }

    @Test
    void noTurnsArePlayedWhenThePlayerIsOut() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = twoForests(player).build();
        player.loseHealth(player.getHealthPoints());
        FightFriends game = scriptedGame(world, MAX_TURNS);

        game.play();

        assertFalse(game.playerIsAlive());
        assertFalse(game.isGameOver());
        assertEquals(0, game.getTurnCount());
        assertEquals("Game over after 0 turns", loggedMessages().getLast());
    }

    @Test
    void defaultGameRunsUntilTurnLimit() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        FightFriends game = new FightFriends(twoForests(player).build());

        game.play();

        assertTrue(game.isGameOver());
        assertTrue(game.getTurnCount() > 0);
        assertEquals(2, player.getVisitedAreas().size());
    }
    @Test
    void observersSeeCommandsAfterWorldChangesAndCanDetach() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = new World.Builder().createGridOfAreas(1, 2, List.of(
                areaFactory.createForest("Home"), areaFactory.createDesert("East")))
                .addPlayer(player).build();
        CommandFactory factory = new CommandFactory((battle, friend) -> new NormalStrategy(),
                (battle, friend) -> new NormalStrategy());
        FightFriends game = new FightFriends(world,
                currentWorld -> factory.createMoveCommand(player, currentWorld, new World.Position(1, 0)), 1);
        List<String> events = new ArrayList<>();
        fightfriends.observers.Observer observer = event -> events.add(event + ": " + world.getPlayerArea().getName());
        game.attach(observer);
        game.attach(observer);
        game.play();
        assertEquals(List.of("Game started: Home", "Turn 1: MOVE: East", "Game over: East"), events);
        game.detach(observer);
        game.notifyObservers("Detached");
        assertEquals(3, events.size());
    }

    @Test
    void mapGridPreservesCoordinatesAndCannotBeEditedByView() {
        World world = new World.Builder().createGridOfAreas(1, 2, List.of(
                areaFactory.createForest("Home"), areaFactory.createDesert("East")))
                .addPlayer((Player) characterFactory.createPlayer("Sam")).build();
        List<List<Area>> grid = world.getAreaGrid();
        assertSame(world.getAreaAt(1, 0), grid.get(0).get(1));
        assertThrows(UnsupportedOperationException.class, () -> grid.clear());
        assertThrows(UnsupportedOperationException.class, () -> grid.get(0).clear());
        world.addArea(areaFactory.createTundra("North"));
        assertEquals(2, grid.get(0).size());
    }
}
