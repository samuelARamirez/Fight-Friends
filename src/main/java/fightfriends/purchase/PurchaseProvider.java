package fightfriends.purchase;

import fightfriends.Collectible;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;

import java.util.List;

/** Supplies which of a merchant's items the player tries to buy. */
public interface PurchaseProvider {
    List<Collectible> chooseItemsToBuy(Merchant merchant, Player player);
}
