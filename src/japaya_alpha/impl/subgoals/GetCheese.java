package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class GetCheese extends ComplexGoal {

    MapLocation closestMine = null;

    public GetCheese() {
        setSubgoal(new Explore());
    }

    protected boolean isDoneImpl() {
        return Globals.RC.getRawCheese() > 50;
    }

    protected void runImpl() {
        // Constructor has us exploring by default

        // Look for a mine
        if (closestMine == null) {
            MapLocation mine = Globals.cheeseMineLocations.getClosest(Globals.location);
            if (mine == null) {
                return; // Keep exploring
            }
            // Pathfind to it
            closestMine = mine;
            setSubgoal(new Pathfind(closestMine));
        }

        // If we are close enough
        // TODO: Increase radius based on rat vision range?
        if (!getSubgoal().getGoalName().equals("NearCheeseMine")
                && Globals.RC.getLocation().isWithinDistanceSquared(closestMine,
                        GameConstants.SQ_CHEESE_SPAWN_RADIUS * GameConstants.SQ_CHEESE_SPAWN_RADIUS)) {
            setSubgoal(new NearCheeseMine(closestMine));
            return;
        }

    }
}
