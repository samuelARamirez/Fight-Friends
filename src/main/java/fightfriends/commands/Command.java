package fightfriends.commands;

import fightfriends.World;
import fightfriends.characters.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Command implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(Command.class);

    protected final CommandType type;
    protected final Player myself;
    protected final World world;

    public Command(CommandType type, Player myself, World world) {
        this.type = type;
        this.myself = myself;
        this.world = world;
    }

    @Override
    public CommandType getType() {
        return type;
    }

    @Override
    public String optionString() {
        return "";
    }

    @Override
    public String summaryString() {
        return optionString();
    }

    @Override
    public boolean endsTurn() {
        return false;
    }

    @Override
    public final void executeCommand() {
        if (execute()) {
            logger.info("Command {} executed successfully by {}", type, myself.getName());
        } else {
            logger.warn("Command {} failed to execute by {}", type, myself.getName());
        }
    }

    protected static String formatHealth(double health) {
        return String.format("%.1f", health);
    }

    protected static String formatGold(double gold) {
        return String.format("$%.2f", gold);
    }
}
