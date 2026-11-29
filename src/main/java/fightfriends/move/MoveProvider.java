package fightfriends.move;

import fightfriends.World;

/** Supplies the position the player tries to move to next. */
public interface MoveProvider {
    World.Position chooseMove(World world);
}
