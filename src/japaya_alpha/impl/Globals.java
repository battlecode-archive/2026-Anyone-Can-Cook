package japaya_alpha.impl;

import battlecode.common.*;

public final class Globals {

    public static RobotController RC;
    public static int ID;

    public static java.util.Random RANDOM;

    public static int MAP_WIDTH;
    public static int MAP_HEIGHT;


    
    public static void init(RobotController rc) {
        RC = rc;
        ID = rc.getID();

        RANDOM = new java.util.Random();
        RANDOM.setSeed(ID);

        MAP_WIDTH = RC.getMapWidth();
        MAP_HEIGHT = RC.getMapHeight();
    }
}
