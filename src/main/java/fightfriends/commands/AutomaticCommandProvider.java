package fightfriends.commands;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.areas.Area;
import fightfriends.artifacts.FriendPotion;
import fightfriends.characters.Character;
import fightfriends.characters.Merchant;
import fightfriends.characters.Player;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import fightfriends.move.MoveProvider;
import fightfriends.purchase.PurchaseProvider;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Plays automatically. In each area it heals any friend under half health whenever it has a potion,
 * tries to take each item, shops at each merchant, and fights each trainer once, then moves on.
 */
public class AutomaticCommandProvider implements CommandProvider {
    private static final double HEALING_THRESHOLD = 0.5;

    private final MoveProvider moves;
    private final PurchaseProvider purchases;
    private final CommandFactory commandFactory;

    // what has already been done during the current visit to an area
    private Area currentArea;
    private final Set<Collectible> itemsTried = new HashSet<>();
    private final Set<Character> charactersMet = new HashSet<>();
    private final Deque<ICommand> plannedPurchases = new ArrayDeque<>();

    public AutomaticCommandProvider(MoveProvider moves, PurchaseProvider purchases, CommandFactory commandFactory) {
        this.moves = moves;
        this.purchases = purchases;
        this.commandFactory = commandFactory;
    }

    @Override
    public ICommand chooseCommand(World world) {
        Player myself = world.getPlayer();
        startVisitIfNewArea(world.getPlayerArea());

        ICommand heal = findHealCommand(myself, world);
        if (heal != null) {
            return heal;
        }
        if (!plannedPurchases.isEmpty()) {
            return plannedPurchases.removeFirst();
        }
        for (Collectible item : world.getPlayerArea().getCollectibles()) {
            if (itemsTried.add(item)) {
                return commandFactory.createTakeCommand(myself, world, item);
            }
        }
        for (Character character : world.getCharactersAt(world.findLocationOf(myself))) {
            if (character.isPlayer() || !charactersMet.add(character)) {
                continue;
            }
            if (character.isMerchant()) {
                planPurchases(myself, world, Merchant.class.cast(character));
                if (!plannedPurchases.isEmpty()) {
                    return plannedPurchases.removeFirst();
                }
            } else if (character.isTrainer()) {
                return commandFactory.createFightCommand(myself, world, Trainer.class.cast(character));
            }
        }
        return commandFactory.createMoveCommand(myself, world, moves.chooseMove(world));
    }

    private void startVisitIfNewArea(Area area) {
        if (area != currentArea) {
            currentArea = area;
            itemsTried.clear();
            charactersMet.clear();
            plannedPurchases.clear();
        }
    }

    private void planPurchases(Player myself, World world, Merchant merchant) {
        for (Collectible item : purchases.chooseItemsToBuy(merchant, myself)) {
            plannedPurchases.addLast(commandFactory.createBuyCommand(myself, world, merchant, item));
        }
    }

    // Any friend under half health gets a potion, as long as there is one to use.
    private ICommand findHealCommand(Player myself, World world) {
        List<FriendPotion> potions = myself.getBackpack().getFriendPotionList();
        if (potions.isEmpty()) {
            return null;
        }
        for (Friend friend : myself.getFriends()) {
            if (friend.getHealth() < friend.getMaxHealth() * HEALING_THRESHOLD) {
                return commandFactory.createHealCommand(myself, world, potions.getFirst(), friend);
            }
        }
        return null;
    }
}
