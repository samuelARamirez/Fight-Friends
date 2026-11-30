package fightfriends.characters;

import fightfriends.Collectible;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Merchant extends Character{
    private final Map<Collectible, Double> itemsForSale;

    public Merchant(String name){
        this(name, new HashMap<>());
    }

    public Merchant(String name, Map<Collectible, Double> itemsForSale){
        super(name);
        this.itemsForSale = itemsForSale;
    }

    public List<Collectible> viewItemsForSale(){
        return itemsForSale.keySet().stream().toList();
    }

    /** Finds the first item with this name; several items can share a name, so prefer the item versions below. */
    public Collectible lookupItemByName(String name){
        return itemsForSale.keySet().stream().filter(
                possibleItem -> Objects.equals(possibleItem.getName(), name)
            ).findFirst().orElse(null);
    }

    public Collectible purchaseItemByName(String name){
        return purchaseItem(lookupItemByName(name));
    }

    /**
     * Sells this exact item
     * @param item the item to sell
     * @return the item, or null if it is not for sale
     */
    public Collectible purchaseItem(Collectible item){
        if(item == null || !itemsForSale.containsKey(item)){
            return null;
        }
        itemsForSale.remove(item);
        return item;
    }

    public void returnItem(Collectible item, double price){
        itemsForSale.put(item, price);
    }

    public Double askPrice(String name){
        return askPrice(lookupItemByName(name));
    }

    /** The price of this exact item, or null if it is not for sale. */
    public Double askPrice(Collectible item){
        return itemsForSale.get(item);
    }

    @Override
    public boolean isMerchant() {
        return true;
    }
}

