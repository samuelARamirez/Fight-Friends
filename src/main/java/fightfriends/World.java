package fightfriends;

import fightfriends.areas.Area;
import fightfriends.areas.AreaContent;
import fightfriends.areas.AreaFactory;
import fightfriends.artifacts.ArtifactFactory;
import fightfriends.characters.Character;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Player;
import fightfriends.friends.FriendFactory;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class World {
    private final List<List<Area>> areas;
    private final Map<Character, Position> charactersToPositions;

    public World() {
        this(new ArrayList<>(), new HashMap<>());
    }

    private World (List<List<Area>> areas, Map<Character, Position> charactersToPositions){
        this.areas = areas;
        this.charactersToPositions = charactersToPositions;
    }

    public Position findLocationOf(Character character){
        return charactersToPositions.get(character);
    }

    public Area getAreaAt(int x, int y) {
        return getAreaAt(new Position(x, y));
    }

    public Area getAreaAt(Position position){
        if (position == null || position.yPos() < 0 || position.yPos() >= areas.size()) {
            return null;
        }
        List<Area> row = areas.get(position.yPos());
        if (position.xPos() < 0 || position.xPos() >= row.size()) {
            return null;
        }
        return row.get(position.xPos());
    }

    public List<Character> getCharactersAt(int x, int y) {
        return getCharactersAt(new Position(x, y));
    }

    public List<Character> getCharactersAt(Position position) {
        List<Character> characters = new ArrayList<>();
        for (Character character : charactersToPositions.keySet()) {
            if (charactersToPositions.get(character).equals(position)) {
                characters.add(character);
            }
        }
        return List.copyOf(characters);
    }

    // The map is the only stored source for both the player and character locations.
    public Player getPlayer() {
        for (Character character : charactersToPositions.keySet()) {
            if (Player.class.isInstance(character)) {
                return Player.class.cast(character);
            }
        }
        return null;
    }

    public Area getPlayerArea() {
        return getAreaAt(findLocationOf(getPlayer()));
    }

    /** The positions directly north, east, south, and west of a position that are inside the world. */
    public List<Position> getNeighborsOf(Position position) {
        List<Position> neighbors = new ArrayList<>();
        int[][] directions = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int[] direction : directions) {
            Position neighbor = new Position(position.xPos() + direction[0], position.yPos() + direction[1]);
            if (getAreaAt(neighbor) != null) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    public boolean movePlayer(int x, int y) {
        Player player = getPlayer();
        Position current = findLocationOf(player);
        Area destination = getAreaAt(x, y);
        if (current == null || destination == null) {
            return false;
        }
        int distance = Math.abs(x - current.xPos()) + Math.abs(y - current.yPos());
        if (distance != 1) {
            return false;
        }
        charactersToPositions.put(player, new Position(x, y));
        player.visitArea(destination);
        return true;
    }

    public boolean pickup(Collectible item) {
        Area area = getPlayerArea();
        if (area == null || !area.getCollectibles().contains(item)) {
            return false;
        }
        if (!getPlayer().pickup(item)) {
            return false;
        }
        area.removeCollectible(item);
        return true;
    }

    // Compatibility with the existing flat-area API while the grid builder is unfinished.
    /** Read-only grid snapshot for views; areas remain the world's domain objects. */
    public List<List<Area>> getAreaGrid() {
        return areas.stream().map(List::copyOf).toList();
    }

    public List<Area> getAreas() {
        return areas.stream().flatMap(List::stream).toList();
    }

    public void addArea(Area area) {
        if (!getAreas().contains(area)) {
            if (areas.isEmpty()) {
                areas.add(new ArrayList<>());
            }
            areas.get(0).add(area);
        }
    }

    public boolean removeArea(Area area) {
        for (int y = 0; y < areas.size(); y++) {
            List<Area> row = areas.get(y);
            int x = row.indexOf(area);
            if (x >= 0) {
                if (!getCharactersAt(x, y).isEmpty()) {
                    return false;
                }
                row.remove(x);
                for (Character character : charactersToPositions.keySet()) {
                    Position position = charactersToPositions.get(character);
                    if (position.yPos() == y && position.xPos() > x) {
                        charactersToPositions.put(character, new Position(position.xPos() - 1, y));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public static class Builder {
        private static final String HOME_VILLAGE_NAME = "Home Village";
        private static final int NUM_WILD_BIOMES = 3;

        private final List<List<Area>> areas;
        private final Map<Character, Position> charactersToPositions;
        private final Random random;
        private final AreaFactory areaFactory;
        private final CharacterFactory characterFactory = new CharacterFactory();
        private final ArtifactFactory artifactFactory = new ArtifactFactory();
        private final FriendFactory friendFactory = new FriendFactory();

        public Builder(){
            this(new Random());
        }

        public Builder(Random random){
            areas = new ArrayList<>();
            charactersToPositions = new HashMap<>();
            this.random = random;
            this.areaFactory = new AreaFactory(random);
        }

        private boolean isInsideGrid(int x, int y) {
            return y >= 0 && y < areas.size() && x >= 0 && x < areas.get(y).size();
        }

        // Areas are supplied row by row; x is the column and y is the row.
        public Builder createGridOfAreas(int rows, int columns, List<Area> gridAreas) {
            if (rows <= 0 || columns <= 0 || gridAreas.size() != rows * columns) {
                throw new IllegalArgumentException("Supply one area for every grid position");
            }
            for (Area area : gridAreas) {
                if (area == null) {
                    throw new IllegalArgumentException("Grid areas cannot be null");
                }
            }
            areas.clear();
            charactersToPositions.clear();
            for (int y = 0; y < rows; y++) {
                List<Area> row = new ArrayList<>();
                for (int x = 0; x < columns; x++) {
                    row.add(gridAreas.get(y * columns + x));
                }
                areas.add(row);
            }
            return this;
        }

        public Builder addCharacterAtXY(int x, int y, Character character) {
            if (y < 0 || y >= areas.size() || x < 0 || x >= areas.get(y).size()) {
                throw new IllegalArgumentException("Character position is outside the world");
            }
            charactersToPositions.put(character, new Position(x, y));
            return this;
        }

        public Builder addPlayerAtXY(int x, int y, Player player) {
            return addCharacterAtXY(x, y, player);
        }

        // n is the number of rows and m is the number of columns, matching createGridOfAreas.
        public Builder randomGridOfNxM(int n, int m){
            if (n <= 0 || m <= 0) {
                throw new IllegalArgumentException("A grid needs at least one row and one column");
            }
            List<Area> gridAreas = new ArrayList<>();
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < m; x++) {
                    gridAreas.add(createRandomWildArea());
                }
            }
            return createGridOfAreas(n, m, gridAreas);
        }

        private Area createRandomWildArea() {
            switch (random.nextInt(NUM_WILD_BIOMES)) {
                case 0: return areaFactory.createForest();
                case 1: return areaFactory.createDesert();
                default: return areaFactory.createTundra();
            }
        }

        // The home village replaces whatever area was at x, y and always has a merchant and a trainer.
        public Builder setHomeVillageAtXY(int x, int y){
            if (!isInsideGrid(x, y)) {
                throw new IllegalArgumentException("Home village position is outside the world");
            }
            areas.get(y).set(x, areaFactory.createVillage(HOME_VILLAGE_NAME));
            addCharacterAtXY(x, y, characterFactory.createMerchant());
            return addCharacterAtXY(x, y, characterFactory.createTrainer());
        }

        public Builder addPlayer(Player player){
            return addPlayerAtXY(0, 0, player);
        }

        public Builder addCharactersRandomly(List<Character> charactersToAdd){
            if (areas.isEmpty()) {
                throw new IllegalStateException("Create the areas before placing characters");
            }
            for (Character character : charactersToAdd) {
                int y = random.nextInt(areas.size());
                int x = random.nextInt(areas.get(y).size());
                addCharacterAtXY(x, y, character);
            }
            return this;
        }

        /**
         * Rolls once per area: first against the area's chance of having any content,
         * then against its content chances to decide what spawns there.
         */
        public Builder populateAreasRandomly(){
            if (areas.isEmpty()) {
                throw new IllegalStateException("Create the areas before populating them");
            }
            for (int y = 0; y < areas.size(); y++) {
                for (int x = 0; x < areas.get(y).size(); x++) {
                    Area area = areas.get(y).get(x);
                    if (random.nextDouble() < area.getChanceOfContent()) {
                        addContentAtXY(x, y, area.chooseContent(random.nextDouble()));
                    }
                }
            }
            return this;
        }

        private void addContentAtXY(int x, int y, AreaContent content) {
            switch (content) {
                case GOLD -> addCollectibleAtXY(x, y, artifactFactory.createGold());
                case ARTIFACT -> addCollectibleAtXY(x, y, artifactFactory.createArtifact());
                case FRIEND -> addCollectibleAtXY(x, y, friendFactory.createFriend());
                case TRAINER -> addCharacterAtXY(x, y, characterFactory.createTrainer());
                case MERCHANT -> addCharacterAtXY(x, y, characterFactory.createMerchant());
            }
        }

        public Builder distributeCollectiblesRandomly(List<Collectible> collectibles){
            if (areas.isEmpty()) {
                throw new IllegalStateException("Create the areas before placing collectibles");
            }
            for (Collectible item : collectibles) {
                int y = random.nextInt(areas.size());
                int x = random.nextInt(areas.get(y).size());
                addCollectibleAtXY(x, y, item);
            }
            return this;
        }

        public Builder addCollectibleAtXY(int x, int y, Collectible thingToAdd){
            if (y < 0 || y >= areas.size() || x < 0 || x >= areas.get(y).size()) {
                throw new IllegalArgumentException("Collectible position is outside the world");
            }
            areas.get(y).get(x).addCollectible(thingToAdd);
            return this;
        }

        public Builder addCharacterToArea(String areaName, Character character){
            for (int y = 0; y < areas.size(); y++) {
                for (int x = 0; x < areas.get(y).size(); x++) {
                    if (areas.get(y).get(x).getName().equals(areaName)) {
                        return addCharacterAtXY(x, y, character);
                    }
                }
            }
            throw new IllegalArgumentException("No area named " + areaName);
        }

        public World build(){
            if (areas.isEmpty()) {
                throw new IllegalStateException("A world needs at least one area");
            }
            int playerCount = 0;
            for (Character character : charactersToPositions.keySet()) {
                if (Player.class.isInstance(character)) {
                    playerCount++;
                }
            }
            if (playerCount != 1) {
                throw new IllegalStateException("A world needs exactly one player");
            }
            List<List<Area>> copiedAreas = new ArrayList<>();
            for (List<Area> row : areas) {
                copiedAreas.add(new ArrayList<>(row));
            }
            World world = new World(copiedAreas, new HashMap<>(charactersToPositions));
            world.getPlayer().visitArea(world.getPlayerArea());
            return world;
        }
    }

    public record Position(int xPos, int yPos){

    }
}
