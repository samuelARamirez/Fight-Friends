package fightfriends.friends;

import fightfriends.Collectible;

/** Base class for animal friends. Add shared stats and behavior here. */
public abstract class Friend implements Collectible {
    private final String name;
    private double health;
    private double maxHealth;
    private double attack;
    private double attackBoostPercent;
    private double speed;
    private int level;
    private int experiencePoints;
    static final int EXPERIENCE_POINTS_NEEDED_RATIO = 100;
    static final double STAT_GROWTH_PER_LEVEL = 0.1;

    protected Friend(String name, double health, double attack, double speed) {
        this(name, health, attack, speed, 1);
    }

    protected Friend(String name, double health, double attack, double speed, int level) {
        if (level < 1) {
            throw new IllegalArgumentException("Friend level must be at least 1");
        }
        // the given stats are the level 1 stats, so they are grown to match the starting level
        double statMultiplier = getStatMultiplier(level);
        this.name = name;
        this.health = health * statMultiplier;
        this.maxHealth = this.health;
        this.attack = attack * statMultiplier;
        this.speed = speed * statMultiplier;
        this.level = level;
        this.experiencePoints = 0;
    }

    /** Stats grow linearly: base * (1 + growth * (level - 1)). */
    private static double getStatMultiplier(int level) {
        return 1 + STAT_GROWTH_PER_LEVEL * (level - 1);
    }

    public void gainExp(int experiencePointsGained) {
        if (experiencePointsGained < 0) {
            throw new IllegalArgumentException("Experience gained must be positive");
        }
        experiencePoints += experiencePointsGained;
    }

    public boolean canLevelUp() {
        return experiencePoints >= getExperiencePointsNeededToLevelUp();
    }

    public void levelUp() {
        if (!canLevelUp()) {
            throw new IllegalStateException("Not enough experience to level up");
        }

        experiencePoints -= getExperiencePointsNeededToLevelUp();
        // scaling by the ratio keeps stats on the linear curve and keeps damaged friends proportionally damaged
        double growth = getStatMultiplier(level + 1) / getStatMultiplier(level);
        level++;
        health *= growth;
        maxHealth *= growth;
        attack *= growth;
        speed *= growth;
    }

    public int getExperiencePointsNeededToLevelUp() {
        return level * EXPERIENCE_POINTS_NEEDED_RATIO;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public String getName() {
        return name;
    }

    public int getLevel() { return level; }

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = health;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    /** Restores health without going over max health; this also revives a knocked out friend. */
    public void heal(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing amount must be positive");
        }
        health = Math.min(maxHealth, health + amount);
    }

    public double getAttack() {
        return attack;
    }

    public void setAttack(double attack) {
        this.attack = attack;
    }

    /** Boosts attack by a percent until the end of the next battle; boosts from several potions add up. */
    public void boostAttackForNextBattle(double percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("Attack boost must be positive");
        }
        attackBoostPercent += percent;
    }

    public double getAttackBoostPercent() {
        return attackBoostPercent;
    }

    /** The attack used in battle, including any boost waiting for the next battle. */
    public double getBattleAttack() {
        return attack * (1 + attackBoostPercent / 100);
    }

    public void clearAttackBoost() {
        attackBoostPercent = 0;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public abstract String getSpecies();

    @Override
    public String toString() {
        return String.format("%s (%s, level %d, health %.1f/%.1f)", name, getSpecies(), level, health, maxHealth);
    }

    public double getPower(){
        return health+attack+speed;
    }
}
