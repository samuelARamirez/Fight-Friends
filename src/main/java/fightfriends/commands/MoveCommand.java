package fightfriends.commands;

import fightfriends.World;
import fightfriends.areas.Area;
import fightfriends.characters.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoveCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(MoveCommand.class);
    private final World.Position destination;

    public MoveCommand(Player myself, World world, World.Position destination) {
        super(CommandType.MOVE, myself, world);
        this.destination = destination;
    }

    @Override
    public String optionString() {
        Area area = world.getAreaAt(destination);
        if (area == null) {
            return "(" + destination.xPos() + ", " + destination.yPos() + ")";
        }
        return area.getName();
    }

    @Override
    public boolean endsTurn() {
        return true;
    }

    @Override
    public boolean execute() {
        if (!world.movePlayer(destination.xPos(), destination.yPos())) {
            logger.info("{} could not move to ({}, {})", myself.getName(), destination.xPos(), destination.yPos());
            return false;
        }
        logger.info("{} moved to {}", myself.getName(), world.getPlayerArea().getName());
        return true;
    }
}
