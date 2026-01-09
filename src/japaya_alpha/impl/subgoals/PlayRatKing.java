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

    protected void runImpl() throws GameActionException {
        // TODO: Refine the spawning location logic

        // Rotate towards the map center
        Direction dir = Globals.RC.getLocation().directionTo(Globals.MAP_CENTER);
        new Turn(dir).run();

        // If our cheese amount is more than 5x the build cost, build a rat
        System.out.println(
                "Global Cheese: " + Globals.RC.getGlobalCheese() + " | Guessed Cost: " + BuildRat.guessBuildCost());
        if (Globals.RC.getGlobalCheese() > 10 * BuildRat.guessBuildCost()
                && new BuildRat(Globals.RC.adjacentLocation(dir).add(dir)).run()) {
            return;
        } else {
            // End our turn if we failed, so we don't get stuck
            Globals.endTurn.run();
        }
    }
}
