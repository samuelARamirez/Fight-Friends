package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.artifacts.FriendPotion;
import fightfriends.battle.ChoiceProvider;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;

/** Creates the player's commands; battles use the given strategy choices for each side. */
public class CommandFactory {
    private final ChoiceProvider battleChoices;
    private final ChoiceProvider enemyChoices;

    public CommandFactory(ChoiceProvider battleChoices, ChoiceProvider enemyChoices) {
        this.battleChoices = battleChoices;
        this.enemyChoices = enemyChoices;
    }

    public ICommand createRestCommand(Player myself, World world) {
        return new RestCommand(myself, world);
    }

    public ICommand createInventoryCommand(Player myself, World world) {
        return new InventoryCommand(myself, world);
    }

    public ICommand createMoveCommand(Player myself, World world, World.Position destination) {
        return new MoveCommand(myself, world, destination);
    }

    public ICommand createTakeCommand(Player myself, World world, Collectible item) {
        return new TakeCommand(myself, world, item);
    }

    public ICommand createBuyCommand(Player myself, World world, Merchant merchant, Collectible item) {
        return new BuyCommand(myself, world, merchant, item);
    }

    public ICommand createFightCommand(Player myself, World world, Trainer opponent) {
        return new FightCommand(myself, world, opponent, battleChoices, enemyChoices);
    }

    public ICommand createHealCommand(Player myself, World world, FriendPotion potion, Friend friend) {
        return new HealCommand(myself, world, potion, friend);
    }
}
