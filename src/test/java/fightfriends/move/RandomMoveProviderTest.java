package fightfriends.move;

import fightfriends.World;
import fightfriends.areas.AreaFactory;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RandomMoveProviderTest {
    private final AreaFactory areaFactory = new AreaFactory();
    private final CharacterFactory characterFactory = new CharacterFactory();

    @Test
    void onlyChoosesNeighborsInsideTheWorld() {
        World world = new World.Builder().createGridOfAreas(2, 2, List.of(
                        areaFactory.createForest("Home"), areaFactory.createForest("East"),
                        areaFactory.createForest("South"), areaFactory.createForest("Southeast")))
                .addPlayer((Player) characterFactory.createPlayer("Sam")).build();
        MoveProvider moves = new RandomMoveProvider(new Random(1));
        List<World.Position> neighbors = List.of(new World.Position(1, 0), new World.Position(0, 1));
        for (int i = 0; i < 50; i++) {
            assertTrue(neighbors.contains(moves.chooseMove(world)));
        }
    }

    @Test
    void staysPutWhenThereAreNoNeighbors() {
        World world = new World.Builder().createGridOfAreas(1, 1, List.of(areaFactory.createForest("Home")))
                .addPlayer((Player) characterFactory.createPlayer("Sam")).build();
        assertEquals(new World.Position(0, 0), new RandomMoveProvider(new Random(1)).chooseMove(world));
    }
}
