package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;
import japaya_alpha.util.Debugger;
import japaya_alpha.util.FastSpatialStorage;

// Placeholder code for the rat king
public final class PlayRatKing extends ComplexGoal {

    MapLocation homeMine = null;

    // Once a rat king, always a rat king
    public boolean isDoneImpl() {
        return false;
    }

    protected void runImpl() throws GameActionException {

        // Pick up cheese if we can (RAT KINGS SHOULD ALWAYS DO THIS, NO REASON NOT TO)
        PickUpCheese.pickUpAllInRange();

        // TODO: Refine the spawning location logic
        // If our cheese amount is more than 10x the build cost, build a rat
        Direction dir = Globals.RC.getLocation().directionTo(Globals.MAP_CENTER);
        if (Globals.RC.getGlobalCheese() > 10 * Globals.RC.getCurrentRatCost()
                && new BuildRat(Globals.RC.adjacentLocation(dir).add(dir)).run()) {
            return;
        }

        // If we are standing on top of our mine, we can skip this business
        if (homeMine == null || !Globals.RC.getLocation().isWithinDistanceSquared(homeMine, 2)) {

            // If we can see our mine, but another king is on top of it, it's not our mine
            if (homeMine != null && Globals.RC.canSenseRobotAtLocation(homeMine)
                    && Globals.RC.senseRobotAtLocation(homeMine).getID() != Globals.RC.getID()) {
                homeMine = null;
                setSubgoal(null);
            }

            // If we don't have a home mine, try to find and claim one
            // If we can't see our home mine, check if it has been claimed
            if (homeMine == null || !Globals.RC.canSenseLocation(homeMine)) {
                homeMine = null;
                // TODO: Maybe we can do this better, but since king number is limited, we can
                // just iterate through the array.
                //
                // We can't just do .contains because of the compression of the king locations
                // in the array. We need it to be off by one
                FastSpatialStorage kings = Globals.getKingLocations();
                MapLocation[] kingIterable = kings.getIterable();
                for (int i = 0; i < Globals.cheeseMineLocations.size; ++i) {
                    MapLocation loc = Globals.cheeseMineLocations.getNthNearest(Globals.RC.getLocation(), i + 1);
                    boolean claimed = false;
                    for (int k = kings.size; --k >= 1;) {
                        if (loc.isWithinDistanceSquared(kingIterable[k], 5)) {
                            claimed = true;
                            continue;
                        }
                    }
                    if (!claimed) {
                        homeMine = loc;
                        break;
                    }
                }

                // If we still didn't find a mine, explore to find one
                if (homeMine == null) {
                    setSubgoalIfDifferentType(new Explore());
                    return;
                }
            }

            // We now have a goal mine, but we are not standing on top of it. Pathfind to
            // stand on top of it.
            setSubgoalIfDifferentType(new Pathfind(homeMine));
            return;
        }

        // We are standing on top of our goal mine, just hang out and collect cheese,
        // that is it.
        //
        // TODO: We have a little bit of freedom to move as long as we stand on top of
        // our mine
        setSubgoal(null);

        new EndTurn().run();
    }
}
