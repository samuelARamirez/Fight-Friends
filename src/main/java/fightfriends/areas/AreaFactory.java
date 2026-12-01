package fightfriends.areas;

import java.util.Random;

public class AreaFactory {
    private static final String[] FOREST_NAMES = {
            "Mosswood", "Whispering Pines", "Bramble Hollow", "Fernhaven",
            "Ravenwood", "Willowshade", "Foxglove Grove", "Crooked Oak"
    };
    private static final String[] DESERT_NAMES = {
            "Sunscorch Basin", "Copper Dunes", "Mirage Flats", "Coyote Canyon",
            "Dustwind Valley", "Amber Wastes", "Glass Sands", "Scorpion Ridge"
    };
    private static final String[] TUNDRA_NAMES = {
            "Frostfang Reach", "Snowdrift Hollow", "Whitewind Plains", "Frozen Echo",
            "Icefall Ridge", "Polar Steppe", "Winterveil", "Shivering Flats"
    };
    private static final String[] VILLAGE_NAMES = {
            "Cloverbrook", "Pebblewick", "Maplecross", "Briarbell",
            "Oakrest", "Little Lantern", "Wrenford", "Honeywell"
    };
    private final Random random;

    public AreaFactory() {
        this(new Random());
    }

    public AreaFactory(Random random) {
        this.random = random;
    }

    public Area createForest() {
        return createForest(FOREST_NAMES[random.nextInt(FOREST_NAMES.length)]);
    }

    public Area createDesert() {
        return createDesert(DESERT_NAMES[random.nextInt(DESERT_NAMES.length)]);
    }

    public Area createTundra() {
        return createTundra(TUNDRA_NAMES[random.nextInt(TUNDRA_NAMES.length)]);
    }

    public Area createVillage() {
        return createVillage(VILLAGE_NAMES[random.nextInt(VILLAGE_NAMES.length)]);
    }


    public Area createDesert(String name) {
        return new Desert(name);
    }

    public Area createForest(String name) {
        return new Forest(name);
    }

    public Area createTundra(String name) {
        return new Tundra(name);
    }

    public Area createVillage(String name) {
        return new Village(name);
    }
}
