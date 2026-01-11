package japaya_alpha.impl.subgoals;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class GetCheese extends ComplexGoal {

    MapLocation lastMine = null;
    Pathfind pathfindToLastMine;

    public GetCheese() {
        setSubgoal(new Explore());
    }

    protected boolean isDoneImpl() {
        // TODO: Write a better way to decide when we have enough cheese
        return Globals.RC.getRawCheese() > 50;
    }

    protected void runImpl() throws GameActionException {
        // Constructor has us exploring by default

        // If we see some cheese, grab it
        if (!Globals.getNearbyCheese().isEmpty()) {
            setSubgoalIfDifferentType(new CollectNearbyCheese());
            return;
        }

        // If we chose a mine, and aren't there yet, keep going there
        if (lastMine != null && !Globals.RC.getLocation().isWithinDistanceSquared(lastMine, 5)) {
            setSubgoal(pathfindToLastMine);
            return;
        }

        // If we don't see a king at the mine and we are below king limit, hang out
        MapLocation closestKing = Globals.getKingLocations().getClosest(Globals.RC.getLocation());
        if (!Globals.RC.getLocation().isWithinDistanceSquared(closestKing, 45)) {
            setSubgoalIfDifferentType(new BecomeKingAtMine());
            return;
        }

        // We are at the last mine, and don't see cheese, pick a new mine
        MapLocation chosenMine = switch (Globals.cheeseMineLocations.size) {
            case 0 -> null;
            case 1 -> {
                MapLocation closest = Globals.cheeseMineLocations.getClosest(Globals.RC.getLocation());
                if (!closest.equals(lastMine)) {
                    yield closest;
                }
                yield null;
            }
            default -> {
                MapLocation[] twoClosest = Globals.cheeseMineLocations.getNClosest(Globals.RC.getLocation(), 2);
                if (twoClosest[0].equals(lastMine)) {
                    yield twoClosest[1];
                }
                yield twoClosest[0];
            }
        };

        // If we foud the mine, pathfind to it
        if (chosenMine != null) {
            lastMine = chosenMine;
            pathfindToLastMine = new Pathfind(lastMine);
            return;
        }

        // If we don't know about any mines, go exploring
        setSubgoalIfDifferentType(new Explore());
    }
}
