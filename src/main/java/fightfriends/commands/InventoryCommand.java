package fightfriends.commands;

import fightfriends.Backpack;
import fightfriends.World;
import fightfriends.artifacts.Artifact;
import fightfriends.characters.Player;
import fightfriends.friends.Friend;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shows the player's health, gold, friends, and backpack without using up the turn. */
public class InventoryCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(InventoryCommand.class);
    private static final String INDENT = "   ";

    public InventoryCommand(Player myself, World world) {
        super(CommandType.INVENTORY, myself, world);
    }

    @Override
    public boolean execute() {
        logger.info(describeInventory());
        return true;
    }

    private String describeInventory() {
        Backpack backpack = myself.getBackpack();
        StringBuilder inventory = new StringBuilder();
        inventory.append(myself.getName()).append("'s inventory\n");
        inventory.append(INDENT).append("Health: ").append(formatHealth(myself.getHealthPoints())).append("\n");
        inventory.append(INDENT).append("Gold: ").append(formatGold(myself.getGoldBalance())).append("\n");
        inventory.append(INDENT).append("Friends:");
        if (myself.getFriends().isEmpty()) {
            inventory.append(" none");
        }
        for (Friend friend : myself.getFriends()) {
            inventory.append("\n").append(INDENT).append(INDENT).append(friend);
        }
        inventory.append("\n").append(INDENT).append("Backpack (").append(backpack.getNumItemsInBackpack())
                .append("/").append(backpack.getCapacity()).append("):");
        if (backpack.getItems().isEmpty()) {
            inventory.append(" empty");
        }
        for (Artifact item : backpack.getItems()) {
            inventory.append("\n").append(INDENT).append(INDENT).append(item);
        }
        return inventory.toString();
    }
}
