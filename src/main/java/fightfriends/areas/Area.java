package fightfriends.areas;

import fightfriends.Collectible;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** A named place in the world. Add exploration behavior here. */
public abstract class Area {
    private final String name;
    private final List<Collectible> collectibles = new ArrayList<>();

    protected static final double GUARANTEED_CONTENT_CHANCE = 1.0;

    protected Area(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addCollectible(Collectible item) {
        if (!collectibles.contains(item)) {
            collectibles.add(item);
        }
    }

    public boolean removeCollectible(Collectible item) {
        return collectibles.remove(item);
    }

    public List<Collectible> getCollectibles() {
        return List.copyOf(collectibles);
    }

    public abstract String getBiome();

    /** Chance that this area spawns anything at all when the world is populated. */
    public double getChanceOfContent() {
        return GUARANTEED_CONTENT_CHANCE;
    }

    /** Chance of each kind of content once something spawns; the chances should add up to 1. */
    public abstract Map<AreaContent, Double> getContentChances();

    /**
     * Picks a kind of content using this area's chances
     * @param roll a random number from 0 (inclusive) to 1 (exclusive)
     * @return the content the roll lands on, or null if this area has no content chances
     */
    public AreaContent chooseContent(double roll) {
        Map<AreaContent, Double> chances = getContentChances();
        AreaContent lastPossibleContent = null;
        double cumulativeChance = 0;
        for (AreaContent content : AreaContent.values()) {
            double chance = chances.getOrDefault(content, 0.0);
            if (chance <= 0) {
                continue;
            }
            lastPossibleContent = content;
            cumulativeChance += chance;
            if (roll < cumulativeChance) {
                return content;
            }
        }
        // rounding can leave the cumulative chance slightly under 1
        return lastPossibleContent;
    }
}
