package fightfriends.commands;

import fightfriends.World;
import fightfriends.artifacts.FriendPotion;
import fightfriends.characters.Player;
import fightfriends.friends.Friend;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Uses a potion from the backpack on one of the player's friends. */
public class HealCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(HealCommand.class);
    private final FriendPotion potion;
    private final Friend friend;

    public HealCommand(Player myself, World world, FriendPotion potion, Friend friend) {
        super(CommandType.HEAL, myself, world);
        this.potion = potion;
        this.friend = friend;
    }

    @Override
    public String optionString() {
        return potion + " on " + friend;
    }

    @Override
    public String summaryString() {
        return friend.getName();
    }

    @Override
    public boolean execute() {
        if (!myself.usePotion(potion, friend)) {
            return false;
        }
        logger.info("{} used {} on {}; health is now {}", myself.getName(), potion.getName(),
                friend.getName(), formatHealth(friend.getHealth()));
        return true;
    }
}
