package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Turn extends Action {
    private final Direction turnDir;

    public Turn(Direction dir) {
        turnDir = dir;
    }

    public boolean canRun() {
        return Globals.RC.canTurn(turnDir);
    }

    protected boolean runImpl() throws GameActionException {
        // Its a no-op if we are already facing the direction, save recalculating
        // globals
        if (Globals.RC.getDirection() == turnDir) {
            return true;
        }
        Globals.RC.turn(turnDir);
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        Globals.resetNearbyRobots();
        Globals.resetCats();

        Globals.updateCheeseMineLocations();
        return true;
    }
}
