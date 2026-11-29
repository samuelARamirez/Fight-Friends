package fightfriends.areas;

import java.util.Map;

public class Tundra extends Area {
    //TODO tune these spawn chances
    private static final double CHANCE_OF_GOLD = .3;
    private static final double CHANCE_OF_ARTIFACT = .2;
    private static final double CHANCE_OF_FRIEND = .2;
    private static final double CHANCE_OF_TRAINER = .25;
    private static final double CHANCE_OF_MERCHANT = .05;

    public Tundra(String name) {
        super(name);
    }

    @Override
    public String getBiome() {
        return "Tundra";
    }

    @Override
    public Map<AreaContent, Double> getContentChances() {
        return Map.of(AreaContent.GOLD, CHANCE_OF_GOLD,
                AreaContent.ARTIFACT, CHANCE_OF_ARTIFACT,
                AreaContent.FRIEND, CHANCE_OF_FRIEND,
                AreaContent.TRAINER, CHANCE_OF_TRAINER,
                AreaContent.MERCHANT, CHANCE_OF_MERCHANT);
    }
}
