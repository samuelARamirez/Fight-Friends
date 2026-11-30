package fightfriends.purchase;

import fightfriends.Collectible;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;

import java.util.List;

/** Tries to buy everything a merchant has; the purchase itself rejects what the player cannot afford or carry. */
public class BuyEverythingProvider implements PurchaseProvider {
    @Override
    public List<Collectible> chooseItemsToBuy(Merchant merchant, Player player) {
        return merchant.viewItemsForSale();
    }
}
