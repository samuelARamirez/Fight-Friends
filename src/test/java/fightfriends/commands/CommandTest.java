package fightfriends.commands;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import fightfriends.Backpack;
import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.areas.AreaFactory;
import fightfriends.artifacts.ArtifactFactory;
import fightfriends.artifacts.FriendPotion;
import fightfriends.battle.ChoiceProvider;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.friends.Friend;
import fightfriends.friends.FriendFactory;
import fightfriends.strategy.NormalStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {
    private final CharacterFactory characterFactory = new CharacterFactory();
    private final AreaFactory areaFactory = new AreaFactory();
    private final ArtifactFactory artifactFactory = new ArtifactFactory();
    private final FriendFactory friendFactory = new FriendFactory();
    private final ChoiceProvider alwaysNormal = (battle, friend) -> new NormalStrategy();
    private final CommandFactory commandFactory = new CommandFactory(alwaysNormal, alwaysNormal);
    private final Logger commandLogger = (Logger) LoggerFactory.getLogger(Command.class);
    private ListAppender<ILoggingEvent> commandLogs;

    @BeforeEach
    void captureCommandLogs() {
        commandLogs = new ListAppender<>();
        commandLogs.start();
        commandLogger.addAppender(commandLogs);
    }

    @AfterEach
    void stopCapturingCommandLogs() {
        commandLogger.detachAppender(commandLogs);
    }

    private List<String> loggedMessages() {
        return commandLogs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    private World oneForest(Player player) {
        return new World.Builder().createGridOfAreas(1, 1, List.of(areaFactory.createForest("Home")))
                .addPlayer(player).build();
    }

    @Test
    void reportsWhetherEachCommandWorked() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);

        commandFactory.createRestCommand(player, world).executeCommand();
        commandFactory.createMoveCommand(player, world, new World.Position(5, 5)).executeCommand();

        assertEquals(List.of("Command REST executed successfully by Sam", "Command MOVE failed to execute by Sam"),
                loggedMessages());
    }

    @Test
    void inventoryListsHealthGoldFriendsAndBackpack() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Friend fox = friendFactory.createFox("Ember");
        player.addFriend(fox);
        Collectible apple = artifactFactory.createFood("apple", 1);
        player.pickup(apple);
        World world = oneForest(player);
        ListAppender<ILoggingEvent> inventoryLogs = new ListAppender<>();
        inventoryLogs.start();
        Logger inventoryLogger = (Logger) LoggerFactory.getLogger(InventoryCommand.class);
        inventoryLogger.addAppender(inventoryLogs);

        ICommand inventory = commandFactory.createInventoryCommand(player, world);
        inventory.executeCommand();
        inventoryLogger.detachAppender(inventoryLogs);

        String shown = inventoryLogs.list.getFirst().getFormattedMessage();
        assertTrue(shown.startsWith("Sam's inventory"));
        assertTrue(shown.contains("Health: 10.0"));
        assertTrue(shown.contains("Gold: $100.00"));
        assertTrue(shown.contains(fox.toString()));
        assertTrue(shown.contains("Backpack (1/5):"));
        assertTrue(shown.contains(apple.toString()));
        assertEquals("", inventory.summaryString());
    }

    @Test
    void emptyInventorySaysSo() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);
        ListAppender<ILoggingEvent> inventoryLogs = new ListAppender<>();
        inventoryLogs.start();
        Logger inventoryLogger = (Logger) LoggerFactory.getLogger(InventoryCommand.class);
        inventoryLogger.addAppender(inventoryLogs);

        commandFactory.createInventoryCommand(player, world).executeCommand();
        inventoryLogger.detachAppender(inventoryLogs);

        String shown = inventoryLogs.list.getFirst().getFormattedMessage();
        assertTrue(shown.contains("Friends: none"));
        assertTrue(shown.contains("Backpack (0/5): empty"));
    }

    @Test
    void summariesNameWhatEachCommandActsOn() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);
        Collectible bread = artifactFactory.createFood("bread", 1);
        Merchant merchant = (Merchant) characterFactory.createMerchant("Marv", new HashMap<>(Map.of(bread, 2.0)));
        FriendPotion potion = (FriendPotion) artifactFactory.createPotion("Water of Life", 30, 10);
        Friend fox = friendFactory.createFox("Ember");

        assertEquals("bread", commandFactory.createTakeCommand(player, world, bread).summaryString());
        assertEquals("Marv", commandFactory.createBuyCommand(player, world, merchant, bread).summaryString());
        assertEquals("Ember", commandFactory.createHealCommand(player, world, potion, fox).summaryString());
        assertEquals("Home", commandFactory.createMoveCommand(player, world, new World.Position(0, 0)).summaryString());
    }

    @Test
    void movingOutsideTheWorldFailsAndNamesTheCoordinates() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);
        ICommand move = commandFactory.createMoveCommand(player, world, new World.Position(5, 5));

        assertEquals("(5, 5)", move.optionString());
        assertFalse(move.execute());
        assertEquals(new World.Position(0, 0), world.findLocationOf(player));
    }

    @Test
    void takingSomethingThatIsNotThereFails() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);

        assertFalse(commandFactory.createTakeCommand(player, world, artifactFactory.createFood("apple", 1)).execute());
    }

    @Test
    void buyingSomethingTooExpensiveFails() {
        Player player = new Player("Sam", 10, new ArrayList<>(), 3, new Backpack(), 1);
        World world = oneForest(player);
        Collectible bread = artifactFactory.createFood("bread", 1);
        Merchant merchant = (Merchant) characterFactory.createMerchant("Marv", new HashMap<>(Map.of(bread, 2.0)));

        assertFalse(commandFactory.createBuyCommand(player, world, merchant, bread).execute());
        assertEquals(List.of(bread), merchant.viewItemsForSale());
    }

    @Test
    void healingWithoutThePotionFails() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = oneForest(player);
        FriendPotion potion = (FriendPotion) artifactFactory.createPotion("Water of Life", 30, 10);

        assertFalse(commandFactory.createHealCommand(player, world, potion, friendFactory.createFox("Ember")).execute());
    }
}
