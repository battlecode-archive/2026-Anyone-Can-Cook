package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.impl.Globals;

public class GrabBabyRatMacro extends Macro {

    public GrabBabyRatMacro() {
        super("movement", "action");
    }

    @Override
    public void runImpl() throws GameActionException {
        //Find the closest grabbable rat
        MapLocation myLoc = Globals.RC.getLocation();

        RobotInfo nearbyRobots[] = Globals.getNearbyRobots();
        int closest = Integer.MAX_VALUE;
        int closestIndex = -1;
        for(int i = nearbyRobots.length; --i >=0;){
            
        }
    }

    @Override
    public void updateCost() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateCost'");
    }

    @Override
    public void updateRisk() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateRisk'");
    }

    @Override
    public String toString() {
        return "{" + "Grab " +
                " cost" + cost.values[0] + ", " + cost.values[1] +
                ", risk" + risk.values[0] + "," + risk.values[1] +
                '}';
    }
}
