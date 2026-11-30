package fightfriends.move;

import fightfriends.World;

import java.util.List;
import java.util.Random;

/** Wanders to a random neighboring area that is inside the world. */
public class RandomMoveProvider implements MoveProvider {
    private final Random random;

    public RandomMoveProvider(Random random) {
        this.random = random;
    }

    @Override
    public World.Position chooseMove(World world) {
        World.Position current = world.findLocationOf(world.getPlayer());
        List<World.Position> neighbors = world.getNeighborsOf(current);
        if (neighbors.isEmpty()) {
            return current;
        }
        return neighbors.get(random.nextInt(neighbors.size()));
    }
}
