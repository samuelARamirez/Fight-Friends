package fightfriends.areas;

import java.util.Map;

public class Desert extends Area {
    private static final double CHANCE_OF_CONTENT = .5;
    //TODO tune these spawn chances
    private static final double CHANCE_OF_GOLD = .4;
    private static final double CHANCE_OF_ARTIFACT = .2;
    private static final double CHANCE_OF_FRIEND = .1;
    private static final double CHANCE_OF_TRAINER = .2;
    private static final double CHANCE_OF_MERCHANT = .1;

    public Desert(String name) {
        super(name);
    }

    @Override
    public String getBiome() {
        return "Desert";
    }

    @Override
    public double getChanceOfContent() {
        return CHANCE_OF_CONTENT;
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
