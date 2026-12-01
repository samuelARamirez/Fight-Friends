package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.FightFriends;
import fightfriends.World;
import fightfriends.areas.AreaFactory;
import fightfriends.artifacts.ArtifactFactory;
import fightfriends.artifacts.FriendPotion;
import fightfriends.battle.ChoiceProvider;
import fightfriends.battle.TerminalChoiceProvider;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import fightfriends.friends.FriendFactory;
import fightfriends.strategy.NormalStrategy;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class TerminalCommandProviderTest {
    private final CharacterFactory characterFactory = new CharacterFactory();
    private final AreaFactory areaFactory = new AreaFactory();
    private final ArtifactFactory artifactFactory = new ArtifactFactory();
    private final FriendFactory friendFactory = new FriendFactory();
    private final ChoiceProvider alwaysNormal = (battle, friend) -> new NormalStrategy();
    private final ByteArrayOutputStream printed = new ByteArrayOutputStream();

    private final Player player = (Player) characterFactory.createPlayer("Sam");
    private final Friend fox = friendFactory.createFox("Ember", 100, 50, 10);
    private final Collectible gold = artifactFactory.createGold("Gold", 25);
    private final Collectible apple = artifactFactory.createFood("apple", 1);
    private final Collectible bread = artifactFactory.createFood("bread", 1);
    private final FriendPotion potion = (FriendPotion) artifactFactory.createPotion("Water of Life", 30, 10);
    private final Merchant merchant = (Merchant) characterFactory.createMerchant("Marv", new HashMap<>(Map.of(bread, 2.0)));
    private final Trainer rival = (Trainer) characterFactory.createTrainer("Rival");

    /**
     * The player starts in Home with something for every kind of command, so the menu is always
     * 1: REST, 2: INVENTORY, 3: MOVE, 4: TAKE, 5: BUY, 6: FIGHT, 7: HEAL.
     */
    private World buildWorld() {
        player.addFriend(fox);
        fox.setHealth(40);
        player.getBackpack().add(potion);
        rival.addFriend(friendFactory.createWolf("Shadow", 10, 1, 10));
        return new World.Builder().createGridOfAreas(1, 2, List.of(
                        areaFactory.createForest("Home"), areaFactory.createForest("East")))
                .addPlayer(player)
                .addCollectibleAtXY(0, 0, gold)
                .addCollectibleAtXY(0, 0, apple)
                .addCharacterAtXY(0, 0, merchant)
                .addCharacterAtXY(0, 0, rival)
                .build();
    }

    // battles read their strategy choices from the same terminal input as the commands
    private CommandProvider terminal(String typedInput) {
        Scanner input = new Scanner(typedInput);
        PrintStream output = new PrintStream(printed);
        CommandFactory commandFactory = new CommandFactory(
                new TerminalChoiceProvider(input, output, new Random(1)), alwaysNormal);
        return new TerminalCommandProvider(input, output, commandFactory);
    }

    @Test
    void showsWhereThePlayerIsAndEveryKindOfCommand() {
        World world = buildWorld();

        terminal("1\n").chooseCommand(world);

        String menu = printed.toString();
        assertTrue(menu.contains("Sam, you are in Home (health 10.0, gold $100.00)"));
        List<String> expectedOptions = List.of("1: REST\n", "2: INVENTORY\n", "3: MOVE [East]\n",
                "4: TAKE [Gold, apple]\n", "5: BUY [Marv]\n", "6: FIGHT [Rival]\n", "7: HEAL [Ember]\n");
        for (String option : expectedOptions) {
            assertTrue(menu.replace("\r\n", "\n").contains(option), "Missing " + option);
        }
    }

    @Test
    void showsEverythingInTheArea() {
        World world = buildWorld();

        terminal("1\n").chooseCommand(world);

        String menu = printed.toString();
        assertTrue(menu.contains("You see: " + gold + ", " + apple));
        assertTrue(menu.contains("Marv (merchant)"));
        assertTrue(menu.contains("Rival (trainer)"));
        assertFalse(menu.contains("Sam (trainer)"));
    }

    @Test
    void saysWhenTheAreaIsEmpty() {
        World world = new World.Builder().createGridOfAreas(1, 1, List.of(areaFactory.createForest("Home")))
                .addPlayer(player).build();

        terminal("1\n").chooseCommand(world);

        assertTrue(printed.toString().contains("You see nothing here."));
    }

    @Test
    void checkingTheInventoryDoesNotEndTheTurn() {
        World world = buildWorld();

        ICommand command = terminal("2\n").chooseCommand(world);

        assertEquals(CommandType.INVENTORY, command.getType());
        assertFalse(command.endsTurn());
    }

    @Test
    void choosesRestToEndTheTurnWithoutMoving() {
        World world = buildWorld();

        ICommand command = terminal("1\n").chooseCommand(world);
        command.executeCommand();

        assertEquals(CommandType.REST, command.getType());
        assertEquals("", command.optionString());
        assertTrue(command.endsTurn());
        assertEquals(new World.Position(0, 0), world.findLocationOf(player));
    }

    @Test
    void onlyNeighborIsChosenWithoutASecondQuestion() {
        World world = buildWorld();

        ICommand command = terminal("3\n").chooseCommand(world);
        command.executeCommand();

        assertEquals(CommandType.MOVE, command.getType());
        assertEquals("East", command.optionString());
        assertTrue(command.endsTurn());
        assertEquals(new World.Position(1, 0), world.findLocationOf(player));
    }

    @Test
    void choosesWhichItemToTake() {
        World world = buildWorld();

        // TAKE, then the second item listed
        ICommand command = terminal("4\n2\n").chooseCommand(world);

        assertTrue(printed.toString().contains("1: " + gold));
        assertTrue(printed.toString().contains("2: " + apple));
        assertEquals(CommandType.TAKE, command.getType());
        assertEquals(apple.toString(), command.optionString());
        assertFalse(command.endsTurn());

        command.executeCommand();
        assertEquals(List.of(gold), world.getAreaAt(0, 0).getCollectibles());
        assertTrue(player.getBackpack().contains(apple));
    }

    @Test
    void buysFromAMerchant() {
        World world = buildWorld();

        ICommand command = terminal("5\n").chooseCommand(world);
        assertEquals(bread + " from Marv for $2.00", command.optionString());
        command.executeCommand();

        assertEquals(CommandType.BUY, command.getType());
        assertTrue(player.getBackpack().contains(bread));
        assertEquals(98, player.getGoldBalance());
    }

    @Test
    void fightsATrainerUsingTerminalStrategyChoices() {
        World world = buildWorld();

        // FIGHT, then Normal for the only battle turn
        ICommand command = terminal("6\n1\n").chooseCommand(world);
        command.executeCommand();

        assertEquals(CommandType.FIGHT, command.getType());
        assertEquals("Rival", command.optionString());
        assertTrue(printed.toString().contains("Choose for Ember (1-4): "));
        assertEquals(110, player.getGoldBalance());
    }

    @Test
    void healsAFriendWithAPotion() {
        World world = buildWorld();

        ICommand command = terminal("7\n").chooseCommand(world);
        assertEquals(potion + " on " + fox, command.optionString());
        command.executeCommand();

        assertEquals(CommandType.HEAL, command.getType());
        // 30% of 100 max health on top of 40
        assertEquals(70, fox.getHealth(), 1e-9);
        assertEquals(10, fox.getAttackBoostPercent());
    }

    @Test
    void asksAgainUntilTheSelectionIsValid() {
        World world = buildWorld();

        ICommand command = terminal("9\nabc\n0\n1\n").chooseCommand(world);

        assertEquals(CommandType.REST, command.getType());
        assertEquals(3, printed.toString().split("Please enter a valid option number.", -1).length - 1);
    }

    @Test
    void closedInputStopsTheGame() {
        World world = buildWorld();

        assertThrows(NoSuchElementException.class, () -> terminal("").chooseCommand(world));
    }
    @Test
    void presentationDemoRunsThroughTheGameLoop() {
        World world = buildWorld();
        // INVENTORY; BUY bread; TAKE gold (first item); HEAL Ember;
        // FIGHT Rival using Normal; INVENTORY again; MOVE to East to end the turn.
        // Buying the only merchant item removes BUY, so HEAL becomes 6 and FIGHT becomes 5.
        CommandProvider commands = terminal("2\n5\n4\n1\n6\n5\n1\n2\n3\n");
        FightFriends game = new FightFriends(world, commands, 1);

        game.play();

        assertEquals(1, game.getTurnCount());
        assertEquals("East", world.getPlayerArea().getName());
        assertEquals(133, player.getGoldBalance()); // 100 - 2 + 25 + 10
        assertTrue(player.getBackpack().contains(bread));
        assertFalse(player.getBackpack().contains(potion));
        assertFalse(world.getAreaAt(0, 0).getCollectibles().contains(gold));
        assertEquals(69, fox.getHealth(), 1e-9); // 40 + 30 healing - 1 damage
        assertEquals(0, fox.getAttackBoostPercent());
        assertEquals(0, rival.getFriends().getFirst().getHealth());
    }
}
