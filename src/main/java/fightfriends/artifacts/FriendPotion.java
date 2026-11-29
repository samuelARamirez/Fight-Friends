package fightfriends.artifacts;

/** Heals a percent of a friend's max health and boosts its attack by a percent for its next battle. */
public class FriendPotion extends Artifact{
    private final double healPercent;
    private final double strengthBoostPercent;

    // keeps potion prices close to what they were when potions healed flat points
    private static final double PERCENT_PER_POWER = 10.0;

    public FriendPotion(String name, double healPercent, double strengthBoostPercent) {
        super(name);
        this.healPercent = healPercent;
        this.strengthBoostPercent = strengthBoostPercent;
    }

    public double getHealPercent(){
        return this.healPercent;
    }

    public double getStrengthBoostPercent(){
        return this.strengthBoostPercent;
    }

    @Override
    public String toString(){
        return String.format("%s (heal: %.2f%%, strength boost: %.2f%%)", this.getName(), healPercent, strengthBoostPercent);
    }

    public double getPower(){
        return (getHealPercent()+getStrengthBoostPercent())/PERCENT_PER_POWER;
    }
}
