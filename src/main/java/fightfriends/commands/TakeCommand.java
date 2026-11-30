package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.characters.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TakeCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(TakeCommand.class);
    private final Collectible item;

    public TakeCommand(Player myself, World world, Collectible item) {
        super(CommandType.TAKE, myself, world);
        this.item = item;
    }

    @Override
    public String optionString() {
        return item.toString();
    }

    @Override
    public String summaryString() {
        return item.getName();
    }

    @Override
    public boolean execute() {
        if (!world.pickup(item)) {
            logger.info("{} could not pick up {}", myself.getName(), item);
            return false;
        }
        logger.info("{} picked up {}", myself.getName(), item);
        return true;
    }
}
