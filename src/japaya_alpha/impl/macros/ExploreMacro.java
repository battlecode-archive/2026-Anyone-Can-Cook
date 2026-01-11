package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.impl.Globals;

public class ExploreMacro extends Macro {
    private MapLocation loc;

    public ExploreMacro() {
        setNewLoc();
    }

    private void setNewLoc() {
        int x = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapWidth());
        int y = Globals.FASTMATH.nextIntBounded(Globals.RC.getMapHeight());
        this.loc = new MapLocation(x, y);
    }

    @Override
    public void runImpl() throws GameActionException {
        if (Globals.RC.canSenseLocation(loc)) {
            // Maybe change to a while loop? Could get bytecode fucked-by rng
            setNewLoc();
        }
        Globals.BUG_NAV.moveTo(loc);
    }

    @Override
    public void updateCost() {
        this.cost.values[0] = Globals.FASTMATH.chebyshevDistance(Globals.RC.getLocation(), loc);
    }

    @Override
    public void updateRisk() {
        // Risk is pretty high since we don't actually know if we're going to find the
        // thing we want
        // TODO: calculate the number of new tiles we'll see

        // For now, we'll always treat explore as having the same risk as going through
        // the entire length of the map a few times
        this.risk.values[0] = 3*Globals.FASTMATH.chebyshevDistance(new MapLocation(0, 0),
                new MapLocation(Globals.RC.getMapHeight(), Globals.RC.getMapWidth()));
    }

    @Override
    public String toString() {
        return "{" + "Explore " + loc +
                " cost" + cost.values[0] + ", " + cost.values[1] +
                ", risk" + risk.values[0] + "," + risk.values[1] +
                '}';
    }
}
