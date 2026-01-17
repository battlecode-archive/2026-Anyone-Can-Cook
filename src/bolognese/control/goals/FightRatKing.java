package bolognese.control.goals;

import bolognese.control.*;
import bolognese.control.actions.*;
import bolognese.impl.*;
import bolognese.util.*;
import battlecode.common.*;

public class FightRatKing extends Goal {

    public static final FightRatKing FIGHT_RAT_KING = new FightRatKing();
    public static final int MAX_EXTRA_DAMAGE = 4;

    private SpatialStorage enemyRatKings;

    @Override
    public NodeDistribution getSubNodes() throws GameActionException {

        enemyRatKings = Globals.enemyRatKings.getSpatialStorage(Globals.RC.getLocation());

        // Only bite for now
        // TODO: Add throwing + maybe traps
        if (enemyRatKings.isEmpty()) {
            // No known king
            return NodeDistribution.EMPTY;
        }
        MapLocation myLoc = Globals.RC.getLocation();
        MapLocation kingLoc = enemyRatKings.getNearest();

        // Move to king if we are out of range
        if (myLoc.distanceSquaredTo(kingLoc) > GameConstants.RAT_KING_ATTACK_DISTANCE_SQUARED) {
            return new NodeDistribution(PathfindMove.get(kingLoc), 1);
        }

        int kingId = Globals.enemyRatKings.getID(kingLoc);

        // Turn to face king if we get turned around for some reason
        if (!Globals.RC.canSenseRobot(kingId)) {
            if (Turn.canTurn() && myLoc.directionTo(kingLoc) != Globals.RC.getDirection()) {
                return new NodeDistribution(Turn.get(myLoc.directionTo(kingLoc)), 1);
            } else {
                return NodeDistribution.EMPTY;
            }
        }

        int kingHp = Globals.enemyRatKings.getHP(kingId);

        // Bite
        int biteCheeseAmount = 0;
        int globalCheese = Globals.RC.getAllCheese();

        // Pick cheese amount to cleanly kill
        for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE; ++d) {
            if (kingHp % d < 2 && (d - GameConstants.RAT_BITE_DAMAGE) <= MAX_EXTRA_DAMAGE) {
                biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                break;
            }
        }

        // Pick cheese amount to get king rat to exactly 50 health (1 shot by trap)
        if (kingHp > TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE
                && kingHp <= TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE
                && (kingHp - (TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE)) <= MAX_EXTRA_DAMAGE) {
            biteCheeseAmount = (kingHp - (TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE))
                    * (kingHp - (TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE));
        }

        // Pick a cheese amount to 1-shot, 2-shot, etc
        for (int i = 1; i < MAX_EXTRA_DAMAGE; ++i) {
            if ((kingHp / i - GameConstants.RAT_BITE_DAMAGE) * (kingHp / i - GameConstants.RAT_BITE_DAMAGE)
                    * i <= globalCheese) {
                biteCheeseAmount = (kingHp / i - GameConstants.RAT_BITE_DAMAGE)
                        * (kingHp / i - GameConstants.RAT_BITE_DAMAGE);
                break;
            }
        }

        // Have to add this line, otherwise the baby rats will try to attack the king
        // rat's center tile (which is unreachable)
        kingLoc = kingLoc.add(kingLoc.directionTo(Globals.RC.getLocation()));

        if (Globals.RC.isActionReady()) {
            return new NodeDistribution(Attack.get(kingLoc, biteCheeseAmount), 1);
        } else {
            return NodeDistribution.EMPTY;
        }

    }

}
