package gorgonzola.util;

import battlecode.common.*;

public class Vision {
    /**
     * @param myLoc     the location of the robot who's vision we are testing
     * @param facingDir which direction the robot is facing
     * @param location  the location we are testing to see if the robot can see
     * @return true if the robot can see the location, false if it can't
     */
    // Bytecode efficient canSee for baby rats
    public static boolean canSee90(MapLocation myLoc,
            Direction facingDir,
            MapLocation location) {

        int dx = location.x - myLoc.x;
        int dy = location.y - myLoc.y;

        // Distance check
        if (dx * dx + dy * dy > UnitType.BABY_RAT.getVisionRadiusSquared())
            return false;

        // CENTER sees everything
        if (facingDir == Direction.CENTER)
            return true;

        int dot = facingDir.dx * dx + facingDir.dy * dy;

        // Behind robot
        if (dot <= 0)
            return false;

        // 90° cone check: 2 * dot^2 >= dx^2 + dy^2
        return (dot * dot * 2) >= (dx * dx + dy * dy);
    }

    /**
     * @param myLoc     the location of the robot who's vision we are testing
     * @param facingDir which direction the robot is facing
     * @param location  the location we are testing to see if the robot can see
     * @return true if the robot can see the location, false if it can't
     */
    // Bytecode efficient canSee for cats
    public static boolean canSee180(MapLocation myLoc,
            Direction facingDir,
            MapLocation location) {

        double dx = location.x - (myLoc.x + 0.5);
        double dy = location.y - (myLoc.y + 0.5);

        // Distance check
        if (dx * dx + dy * dy > UnitType.CAT.getVisionRadiusSquared())
            return false;

        // CENTER sees everything
        if (facingDir == Direction.CENTER)
            return true;

        // 180° cone: anything in front
        return (facingDir.dx * dx + facingDir.dy * dy) >= 0;
    }
}
