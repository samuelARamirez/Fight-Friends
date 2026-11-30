package fightfriends.move;

import fightfriends.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Wanders to a random neighboring area that is inside the world. */
public class RandomMoveProvider implements MoveProvider {
    private static final int[][] DIRECTIONS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final Random random;

    public RandomMoveProvider(Random random) {
        this.random = random;
    }

    @Override
    public World.Position chooseMove(World world) {
        World.Position current = world.findLocationOf(world.getPlayer());
        List<World.Position> neighbors = new ArrayList<>();
        for (int[] direction : DIRECTIONS) {
            World.Position neighbor = new World.Position(current.xPos() + direction[0], current.yPos() + direction[1]);
            if (world.getAreaAt(neighbor) != null) {
                neighbors.add(neighbor);
            }
        }
        if (neighbors.isEmpty()) {
            return current;
        }
        return neighbors.get(random.nextInt(neighbors.size()));
    }
}
