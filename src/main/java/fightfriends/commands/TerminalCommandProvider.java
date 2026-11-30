package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.artifacts.FriendPotion;
import fightfriends.characters.Character;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Lets a person choose each command from the command line: first the kind of action, then which one. */
public class TerminalCommandProvider implements CommandProvider {
    private final Scanner input;
    private final PrintStream output;
    private final CommandFactory commandFactory;

    public TerminalCommandProvider(Scanner input, PrintStream output, CommandFactory commandFactory) {
        this.input = input;
        this.output = output;
        this.commandFactory = commandFactory;
    }

    @Override
    public ICommand chooseCommand(World world) {
        List<ICommand> options = getAvailableCommands(world);
        CommandType type = getGeneralCommandChoice(options, world);
        return getSpecificCommandChoice(type, options);
    }

    private ICommand getSpecificCommandChoice(CommandType selectedType, List<ICommand> options) {
        List<ICommand> choices = options.stream()
                .filter(command -> command.getType() == selectedType)
                .toList();
        if (choices.size() == 1) {
            return choices.getFirst();
        }

        printSpecificChoices(choices);

        return choices.get(readChoiceIndex(choices.size()));
    }

    private int readChoiceIndex(int numberOfChoices) {
        while (true) {
            output.print("Enter your selection: ");
            output.flush();
            if (!input.hasNextLine()) {
                throw new NoSuchElementException("Terminal input closed");
            }

            try {
                int choice = Integer.parseInt(input.nextLine().trim());

                if (choice >= 1 && choice <= numberOfChoices) {
                    return choice - 1;
                }
            } catch (NumberFormatException e) {
                // Ask again.
            }

            output.println("Please enter a valid option number.");
        }
    }

    private void printSpecificChoices(List<ICommand> choices) {
        for (int i = 0; i < choices.size(); i++) {
            output.println((i + 1) + ": " + choices.get(i).optionString());
        }
    }

    private CommandType getGeneralCommandChoice(List<ICommand> options, World world) {
        List<CommandType> choices = getCommandTypeOptions(options);
        Player player = world.getPlayer();

        output.println(player.getName() + ", you are in " + world.getPlayerArea().getName()
                + String.format(" (health %.1f, gold $%.2f)", player.getHealthPoints(), player.getGoldBalance()));
        output.println(describeSurroundings(world));
        printGeneralChoices(choices, options);

        return choices.get(readChoiceIndex(choices.size()));
    }

    // Lists the items on the ground and the other characters in the player's area.
    private String describeSurroundings(World world) {
        List<String> things = new ArrayList<>();
        for (Collectible item : world.getPlayerArea().getCollectibles()) {
            things.add(item.toString());
        }
        for (Character character : world.getCharactersAt(world.findLocationOf(world.getPlayer()))) {
            if (character.isMerchant()) {
                things.add(character.getName() + " (merchant)");
            } else if (character.isTrainer() && !character.isPlayer()) {
                things.add(character.getName() + " (trainer)");
            }
        }
        if (things.isEmpty()) {
            return "You see nothing here.";
        }
        return "You see: " + String.join(", ", things);
    }

    // Each kind of command is followed by what it acts on, like TAKE [Gold, apple].
    private void printGeneralChoices(List<CommandType> choices, List<ICommand> options) {
        for (int i = 0; i < choices.size(); i++) {
            output.println((i + 1) + ": " + choices.get(i) + describeTargets(choices.get(i), options));
        }
    }

    private String describeTargets(CommandType type, List<ICommand> options) {
        List<String> targets = options.stream()
                .filter(command -> command.getType() == type)
                .map(ICommand::summaryString)
                .filter(summary -> !summary.isEmpty())
                .distinct()
                .toList();
        if (targets.isEmpty()) {
            return "";
        }
        return " [" + String.join(", ", targets) + "]";
    }

    private List<CommandType> getCommandTypeOptions(List<ICommand> options) {
        List<CommandType> generalCommandOptions = new ArrayList<>();
        for (ICommand option : options) {
            if (generalCommandOptions.contains(option.getType())) {
                continue;
            }
            generalCommandOptions.add(option.getType());
        }
        return generalCommandOptions;
    }

    private List<ICommand> getAvailableCommands(World world) {
        Player myself = world.getPlayer();
        World.Position position = world.findLocationOf(myself);
        List<ICommand> availableCommands = new ArrayList<>();

        availableCommands.add(commandFactory.createRestCommand(myself, world));
        availableCommands.add(commandFactory.createInventoryCommand(myself, world));

        for (World.Position neighbor : world.getNeighborsOf(position)) {
            availableCommands.add(commandFactory.createMoveCommand(myself, world, neighbor));
        }

        for (Collectible item : world.getPlayerArea().getCollectibles()) {
            availableCommands.add(commandFactory.createTakeCommand(myself, world, item));
        }

        for (Character character : world.getCharactersAt(position)) {
            if (character.isMerchant()) {
                Merchant merchant = Merchant.class.cast(character);
                for (Collectible item : merchant.viewItemsForSale()) {
                    availableCommands.add(commandFactory.createBuyCommand(myself, world, merchant, item));
                }
            }
        }

        for (Character character : world.getCharactersAt(position)) {
            if (character.isTrainer() && !character.isPlayer()) {
                availableCommands.add(commandFactory.createFightCommand(myself, world, Trainer.class.cast(character)));
            }
        }

        for (FriendPotion potion : myself.getBackpack().getFriendPotionList()) {
            for (Friend friend : myself.getFriends()) {
                availableCommands.add(commandFactory.createHealCommand(myself, world, potion, friend));
            }
        }

        return availableCommands;
    }
}
