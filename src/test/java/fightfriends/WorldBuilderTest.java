package fightfriends;

import fightfriends.areas.Area;
import fightfriends.areas.AreaFactory;
import fightfriends.artifacts.Artifact;
import fightfriends.battle.FixedRandom;
import fightfriends.characters.Character;
import fightfriends.characters.Player;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Trainer;
import fightfriends.friends.Friend;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class WorldBuilderTest {
    private final CharacterFactory characterFactory = new CharacterFactory();
    private final AreaFactory areaFactory = new AreaFactory();

    private World.Builder grid() {
        return new World.Builder().createGridOfAreas(2, 2,
                List.of(areaFactory.createForest("Home"),
                areaFactory.createDesert("East"),
                areaFactory.createForest("South"),
                areaFactory.createDesert("Southeast")));
    }

    @Test
    void placesCharactersAndFindsAreasByCoordinates() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        Trainer trainer = (Trainer) characterFactory.createTrainer("Rival");
        World world = grid().addPlayerAtXY(1, 1, player)
                .addCharacterToArea("East", trainer).build();
        assertEquals(1, world.findLocationOf(player).xPos());
        assertEquals(1, world.findLocationOf(player).yPos());
        assertEquals("East", world.getAreaAt(1, 0).getName());
        assertEquals(List.of(trainer), world.getCharactersAt(1, 0));
        assertTrue(player.hasVisited(world.getAreaAt(1, 1)));
    }

    @Test
    void movesVerticallyAndBackWithoutRepeatingVisits() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = grid().addPlayer(player).build();
        assertTrue(world.movePlayer(0, 1));
        assertFalse(world.getCharactersAt(0, 0).contains(player));
        assertTrue(world.movePlayer(0, 0));
        assertEquals(2, player.getVisitedAreas().size());
    }

    @Test
    void rejectsDiagonalStationaryAndOutOfBoundsMoves() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = grid().addPlayer(player).build();
        assertFalse(world.movePlayer(1, 1));
        assertFalse(world.movePlayer(0, 0));
        assertFalse(world.movePlayer(2, 0));
        assertFalse(world.movePlayer(0, -1));
        assertFalse(world.movePlayer(0, 2));
        assertEquals(0, world.findLocationOf(player).xPos());
        assertEquals(0, world.findLocationOf(player).yPos());
        assertEquals(1, player.getVisitedAreas().size());
    }

    @Test
    void validatesGridAndCharacterPlacement() {
        assertThrows(IllegalArgumentException.class,
                () -> new World.Builder().createGridOfAreas(0, 1, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new World.Builder().createGridOfAreas(2, 2, List.of(areaFactory.createForest("Home"))));
        assertThrows(IllegalArgumentException.class,
                () -> grid().addPlayerAtXY(-1, 0, (Player) characterFactory.createPlayer("Sam")));
        assertThrows(IllegalArgumentException.class,
                () -> grid().addCharacterToArea("Missing", (Trainer) characterFactory.createTrainer("Rival")));
    }

    @Test
    void requiresAreasAndExactlyOnePlayer() {
        assertThrows(IllegalStateException.class, () -> new World.Builder().build());
        assertThrows(IllegalStateException.class, () -> grid().build());
        assertThrows(IllegalStateException.class, () -> grid()
                .addPlayer((Player) characterFactory.createPlayer("Sam")).addPlayer((Player) characterFactory.createPlayer("Other")).build());
    }

    @Test
    void builderChangesDoNotChangeBuiltWorld() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World.Builder builder = grid().addPlayer(player);
        World world = builder.build();
        builder.addPlayerAtXY(1, 1, player);
        builder.createGridOfAreas(1, 1, List.of(areaFactory.createForest("Replacement")));
        assertEquals(4, world.getAreas().size());
        assertEquals(0, world.findLocationOf(player).xPos());
        assertEquals(0, world.findLocationOf(player).yPos());
        assertEquals("Home", world.getAreaAt(0, 0).getName());
    }

    @Test
    void randomGridUsesWildBiomesWithPlaceNames() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = new World.Builder(new Random(1)).randomGridOfNxM(3, 4).addPlayer(player).build();
        assertEquals(12, world.getAreas().size());
        assertNull(world.getAreaAt(4, 0));
        assertNotNull(world.getAreaAt(3, 2));
        assertNull(world.getAreaAt(0, 3));
        for (Area area : world.getAreas()) {
            assertTrue(List.of("Forest", "Desert", "Tundra").contains(area.getBiome()));
        }
        assertEquals("Copper Dunes", world.getAreaAt(2, 1).getName());
        for (Area area : world.getAreas()) {
            assertFalse(area.getName().contains("("));
            assertFalse(area.getName().isBlank());
        }
        assertThrows(IllegalArgumentException.class, () -> new World.Builder().randomGridOfNxM(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new World.Builder().randomGridOfNxM(3, 0));
    }

    @Test
    void homeVillageHasAMerchantAndATrainer() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = grid().setHomeVillageAtXY(1, 1).addPlayer(player).build();
        assertEquals("Village", world.getAreaAt(1, 1).getBiome());
        assertEquals("Home Village", world.getAreaAt(1, 1).getName());
        List<Character> villagers = world.getCharactersAt(1, 1);
        assertEquals(2, villagers.size());
        assertTrue(villagers.stream().anyMatch(Character::isMerchant));
        assertTrue(villagers.stream().anyMatch(Character::isTrainer));
        assertThrows(IllegalArgumentException.class, () -> grid().setHomeVillageAtXY(2, 0));
        assertThrows(IllegalArgumentException.class, () -> grid().setHomeVillageAtXY(0, -1));
    }

    @Test
    void addsCharactersRandomlyInsideTheWorld() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        List<Character> trainers = List.of(characterFactory.createTrainer("A"), characterFactory.createTrainer("B"),
                characterFactory.createTrainer("C"));
        World world = grid().addPlayer(player).addCharactersRandomly(trainers).build();
        for (Character trainer : trainers) {
            assertNotNull(world.getAreaAt(world.findLocationOf(trainer)));
        }
        assertThrows(IllegalStateException.class, () -> new World.Builder().addCharactersRandomly(trainers));
    }

    @Test
    void populatingSpawnsEachKindOfContent() {
        // forest chances add up to: gold < .2, artifact < .5, friend < .8, trainer < .95, merchant < 1
        World world = new World.Builder(new FixedRandom(0, .1, 0, .3, 0, .6, 0, .9, 0, .97))
                .createGridOfAreas(1, 5, List.of(areaFactory.createForest("A"), areaFactory.createForest("B"),
                        areaFactory.createForest("C"), areaFactory.createForest("D"), areaFactory.createForest("E")))
                .populateAreasRandomly()
                .addPlayer((Player) characterFactory.createPlayer("Sam")).build();
        assertInstanceOf(Gold.class, world.getAreaAt(0, 0).getCollectibles().getFirst());
        assertInstanceOf(Artifact.class, world.getAreaAt(1, 0).getCollectibles().getFirst());
        assertInstanceOf(Friend.class, world.getAreaAt(2, 0).getCollectibles().getFirst());
        assertTrue(world.getCharactersAt(3, 0).getFirst().isTrainer());
        assertTrue(world.getCharactersAt(4, 0).getFirst().isMerchant());
    }

    @Test
    void populatingRespectsEachAreasChanceOfContent() {
        // the first desert misses its 50% roll, the second hits it, and the village never spawns anything
        World world = new World.Builder(new FixedRandom(.6, .4, 0, 0))
                .createGridOfAreas(1, 3, List.of(areaFactory.createDesert("Dry"), areaFactory.createDesert("Dunes"),
                        areaFactory.createVillage("Home")))
                .populateAreasRandomly()
                .addPlayer((Player) characterFactory.createPlayer("Sam")).build();
        assertTrue(world.getAreaAt(0, 0).getCollectibles().isEmpty());
        assertInstanceOf(Gold.class, world.getAreaAt(1, 0).getCollectibles().getFirst());
        assertTrue(world.getAreaAt(2, 0).getCollectibles().isEmpty());
        assertEquals(1, world.getCharactersAt(0, 0).size());
        assertThrows(IllegalStateException.class, () -> new World.Builder().populateAreasRandomly());
    }

    @Test
    void removingAnAreaPreservesCharacterLocations() {
        Player player = (Player) characterFactory.createPlayer("Sam");
        World world = grid().addPlayerAtXY(1, 0, player).build();
        Area home = world.getAreaAt(0, 0);
        Area occupied = world.getAreaAt(1, 0);
        assertFalse(world.removeArea(occupied));
        assertTrue(world.removeArea(home));
        assertEquals(0, world.findLocationOf(player).xPos());
        assertEquals(0, world.findLocationOf(player).yPos());
        assertSame(occupied, world.getAreaAt(world.findLocationOf(player)));
    }
}
