package carbonara.control.goals;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.control.actions.EndTurn;
import carbonara.control.actions.Move;
import carbonara.impl.*;

public final class Economy extends Goal {

    public static final Economy ECONOMY = new Economy();

    private NodeDistribution distribution = new NodeDistribution(
            new Node[] { null, CollectVisibleCheese.COLLECT_VISIBLE_CHEESE },
            new int[] { 1, 3 });

    private MapLocation lastMine = null;

    public NodeDistribution getSubNodes() throws GameActionException {
        // Collect cheese
        if (Globals.RC.getRawCheese() < 50) {
            // Find a mine if we don't know about one yet
            if (Globals.cheeseMineLocations.isEmpty()) {
                distribution.nodes[0] = ExploreRandom.EXPLORE;
                return distribution;
            }

            // If we do know about a mine, go to it
            if (lastMine != null) {
                // Pathfind to the mine until we are adjacent to it
                if (!Globals.RC.getLocation().isWithinDistanceSquared(lastMine, 2)) {
                    distribution.nodes[0] = PathfindMove.get(lastMine);
                    return distribution;
                } else {
                    // Once we are there, if there is a rat on top of the mine, it is probably
                    // trying to become a king. We can sit there and help it transform
                    if (Globals.RC.canSenseRobotAtLocation(lastMine)) {
                        distribution.nodes[0] = EndTurn.END_TURN;
                        return distribution;
                    }
                }
            }

            // If we are at the last mine and don't see any cheese, pick a new mine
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

            // If we found a new mine, pathfind to it
            if (chosenMine != null) {
                lastMine = chosenMine;
                distribution.nodes[0] = PathfindMove.get(lastMine);
                return distribution;
            }

            distribution.nodes[0] = ExploreRandom.EXPLORE;
            return distribution;
        }

        // Get cheese to a king
        return GetCheeseToKing.GET_CHEESE_TO_KING.getSubNodes();
    }
}
