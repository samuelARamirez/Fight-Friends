package fightfriends.areas;

import java.util.Map;

/** A safe area whose residents are placed on purpose instead of spawning randomly. */
public class Village extends Area {
    private static final double CHANCE_OF_CONTENT = 0.0;

    public Village(String name) {
        super(name);
    }

    @Override
    public String getBiome() {
        return "Village";
    }

    @Override
    public double getChanceOfContent() {
        return CHANCE_OF_CONTENT;
    }

    @Override
    public Map<AreaContent, Double> getContentChances() {
        return Map.of();
    }
}
