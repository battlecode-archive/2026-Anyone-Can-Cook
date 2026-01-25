package gorgonzola.goals;

import battlecode.common.*;
import fettuccine.goals.BugNavGoal;
import gorgonzola.Actions;
import gorgonzola.Globals;
import gorgonzola.data.RatKingInfo;

public class FightRatKing {

    public static final int MAX_EXTRA_DAMAGE = 4;

    public static void evaluate(int weight) throws GameActionException {
        RatKingInfo enemyKings = Globals.enemyRatKings.get();

        // If we don't know about a king, we can't do anything
        if (enemyKings.isEmpty()) {
            return;
        }

        MapLocation myLoc = Globals.RC.getLocation();
        MapLocation kingLoc = enemyKings.getClosest(myLoc);

        Direction dirToKing = myLoc.directionTo(kingLoc);

        Globals.RC.setIndicatorLine(myLoc, kingLoc, 0, 255, 0);

        // Move to king if we are out of range
        if (myLoc.distanceSquaredTo(kingLoc) > GameConstants.RAT_KING_ATTACK_DISTANCE_SQUARED) {
            Actions.pushAction((char)weight, Actions.ID.BUGNAV_MOVE, kingLoc);
            return;
        }

        // If we can't see the location, turn to it
        if (!Globals.RC.canSenseLocation(kingLoc)) {
            if (Actions.canTurn(dirToKing)) {
                Actions.pushAction((char) weight, Actions.ID.TURN, dirToKing);
            }
            return;
        }

        // If loc is empty, remove
        if (!Globals.RC.canSenseRobotAtLocation(kingLoc)) {
            enemyKings.remove(kingLoc);
            return;
        }

        RobotInfo kingInfo = Globals.RC.senseRobotAtLocation(kingLoc);

        // If it is not an opponent king, remove
        if (!kingInfo.getType().isRatKingType() || kingInfo.getTeam().equals(Globals.RC.getTeam())) {
            return;
        }

        // We can't attack if we aren't action ready
        if (!Globals.RC.isActionReady()) {
            return;
        }

        int kingHp = kingInfo.getHealth();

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

        if (Globals.RC.canAttack(kingLoc, biteCheeseAmount)) {
            Actions.pushAction((char) weight, Actions.ID.ATTACK, kingLoc, biteCheeseAmount);
        }

        return;
    }
}
