package carbonara.control.actions;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.*;

public final class TransferCheese extends Action {

    private static final LocIntToIntMap transferCheeseIndices = new LocIntToIntMap();

    public static TransferCheese get(MapLocation loc, int cheese) {
        int id = transferCheeseIndices.get(loc, cheese);
        if (id == -1) {
            TransferCheese transferCheese = new TransferCheese(loc, cheese);
            id = transferCheeseIndices.put(loc, cheese, transferCheese.ID);
            return transferCheese;
        }
        return (TransferCheese) Node.Pool.get(id);
    }

    private final MapLocation goalLoc;
    private final int cheeseAmt;

    public TransferCheese(MapLocation loc, int cheese) {
        goalLoc = loc;
        cheeseAmt = cheese;
    }

    public boolean canRun() {
        return Globals.RC.canTransferCheese(goalLoc, cheeseAmt);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.transferCheese(goalLoc, cheeseAmt);
        return true;
    }

    @Override
    protected String paramString() {
        return new StringBuilder().append(goalLoc).append(", ").append(cheeseAmt).toString();
    }
}
