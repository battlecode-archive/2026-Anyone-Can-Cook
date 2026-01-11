package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.util.Debugger;

public final class Move extends Action {
    private final Direction goalDir;

    public Move(Direction dir) {
        goalDir = dir;
    }

    public boolean canRun() {
        // TODO: Take this out eventually, just for debugging
        if (goalDir.equals(Direction.CENTER)) {
            Debugger.error("Tried to move to the center");
        }
        return !goalDir.equals(Direction.CENTER) && Globals.RC.canMove(goalDir);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.move(goalDir);
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        Globals.resetNearbyRobots();
        Globals.resetCats();

        Globals.updateCheeseMineLocations();
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.updateKingLocation();
        }
        return true;
    }
}
