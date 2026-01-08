package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;

// Placeholder code for the rat king
public final class PlayRatKing extends LeafGoal {

    // Once a rat king, always a rat king
    public boolean isDone() {
        return false;
    }

    boolean hasSpawnedBaby = false;

    protected void runImpl() throws GameActionException {
        // If we already spawned a baby, end our turn
        if (hasSpawnedBaby) {
            Globals.endTurn.run();
            return;
        }

        // Otherwise, try to spawn a baby
        MapLocation buildLoc = Globals.RC.adjacentLocation(Direction.SOUTH).add(Direction.SOUTH);
        BuildRat builder = new BuildRat(buildLoc);
        if (builder.run()) {
            hasSpawnedBaby = true;
        }

        // End our turn if we failed, so we don't get stuck
        Globals.endTurn.run();
    }
}
