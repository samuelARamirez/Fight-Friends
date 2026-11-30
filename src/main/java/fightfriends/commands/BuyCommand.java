package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BuyCommand extends Command {
    private static final Logger logger = LoggerFactory.getLogger(BuyCommand.class);
    private final Merchant merchant;
    private final Collectible item;

    public BuyCommand(Player myself, World world, Merchant merchant, Collectible item) {
        super(CommandType.BUY, myself, world);
        this.merchant = merchant;
        this.item = item;
    }

    @Override
    public String optionString() {
        return item + " from " + merchant.getName() + " for " + formatGold(merchant.askPrice(item));
    }

    @Override
    public String summaryString() {
        return merchant.getName();
    }

    @Override
    public boolean execute() {
        if (!myself.purchaseItem(merchant, item)) {
            return false;
        }
        logger.info("{} bought {} from {}", myself.getName(), item, merchant.getName());
        return true;
    }
}
