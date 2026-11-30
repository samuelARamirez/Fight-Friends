package fightfriends.commands;

import fightfriends.World;
import fightfriends.characters.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Ends the turn without moving. */
public class RestCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(RestCommand.class);

    public RestCommand(Player myself, World world) {
        super(CommandType.REST, myself, world);
    }

    @Override
    public boolean endsTurn() {
        return true;
    }

    @Override
    public boolean execute() {
        logger.info("{} rested", myself.getName());
        return true;
    }
}
