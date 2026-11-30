package fightfriends.commands;

import fightfriends.World;

/** Supplies the player's next command. */
public interface CommandProvider {
    ICommand chooseCommand(World world);
}
