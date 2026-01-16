package bolognese.impl.cached;

import battlecode.common.*;

import bolognese.impl.*;

public final class CachedRobotInfoArray implements Cached<RobotInfo[]> {
    private RobotInfo[] robotInfos;

    public void reset() {
        robotInfos = null;
        get(); // Just reload by force TODO: whatever fix this
    }

    public RobotInfo[] get() {
        if (robotInfos == null) {
            robotInfos = Globals.RC.senseNearbyRobots();
            Globals.updateEnemyRatKingsAndCats();
        }
        return robotInfos;
    }

    public boolean isCached() {
        return robotInfos != null;
    }

    public void updateRobotInfo(MapLocation loc) throws GameActionException {
        switch (get().length) {
            case 81: // entire rat king vision radius
                if (robotInfos[80] != null && robotInfos[80].getLocation().equals(loc)) {
                    robotInfos[80] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 80:
                if (robotInfos[79] != null && robotInfos[79].getLocation().equals(loc)) {
                    robotInfos[79] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 79:
                if (robotInfos[78] != null && robotInfos[78].getLocation().equals(loc)) {
                    robotInfos[78] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 78:
                if (robotInfos[77] != null && robotInfos[77].getLocation().equals(loc)) {
                    robotInfos[77] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 77:
                if (robotInfos[76] != null && robotInfos[76].getLocation().equals(loc)) {
                    robotInfos[76] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 76:
                if (robotInfos[75] != null && robotInfos[75].getLocation().equals(loc)) {
                    robotInfos[75] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 75:
                if (robotInfos[74] != null && robotInfos[74].getLocation().equals(loc)) {
                    robotInfos[74] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 74:
                if (robotInfos[73] != null && robotInfos[73].getLocation().equals(loc)) {
                    robotInfos[73] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 73:
                if (robotInfos[72] != null && robotInfos[72].getLocation().equals(loc)) {
                    robotInfos[72] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 72:
                if (robotInfos[71] != null && robotInfos[71].getLocation().equals(loc)) {
                    robotInfos[71] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 71:
                if (robotInfos[70] != null && robotInfos[70].getLocation().equals(loc)) {
                    robotInfos[70] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 70:
                if (robotInfos[69] != null && robotInfos[69].getLocation().equals(loc)) {
                    robotInfos[69] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 69:
                if (robotInfos[68] != null && robotInfos[68].getLocation().equals(loc)) {
                    robotInfos[68] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 68:
                if (robotInfos[67] != null && robotInfos[67].getLocation().equals(loc)) {
                    robotInfos[67] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 67:
                if (robotInfos[66] != null && robotInfos[66].getLocation().equals(loc)) {
                    robotInfos[66] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 66:
                if (robotInfos[65] != null && robotInfos[65].getLocation().equals(loc)) {
                    robotInfos[65] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 65:
                if (robotInfos[64] != null && robotInfos[64].getLocation().equals(loc)) {
                    robotInfos[64] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 64:
                if (robotInfos[63] != null && robotInfos[63].getLocation().equals(loc)) {
                    robotInfos[63] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 63:
                if (robotInfos[62] != null && robotInfos[62].getLocation().equals(loc)) {
                    robotInfos[62] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 62:
                if (robotInfos[61] != null && robotInfos[61].getLocation().equals(loc)) {
                    robotInfos[61] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 61:
                if (robotInfos[60] != null && robotInfos[60].getLocation().equals(loc)) {
                    robotInfos[60] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 60:
                if (robotInfos[59] != null && robotInfos[59].getLocation().equals(loc)) {
                    robotInfos[59] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 59:
                if (robotInfos[58] != null && robotInfos[58].getLocation().equals(loc)) {
                    robotInfos[58] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 58:
                if (robotInfos[57] != null && robotInfos[57].getLocation().equals(loc)) {
                    robotInfos[57] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 57:
                if (robotInfos[56] != null && robotInfos[56].getLocation().equals(loc)) {
                    robotInfos[56] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 56:
                if (robotInfos[55] != null && robotInfos[55].getLocation().equals(loc)) {
                    robotInfos[55] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 55:
                if (robotInfos[54] != null && robotInfos[54].getLocation().equals(loc)) {
                    robotInfos[54] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 54:
                if (robotInfos[53] != null && robotInfos[53].getLocation().equals(loc)) {
                    robotInfos[53] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 53:
                if (robotInfos[52] != null && robotInfos[52].getLocation().equals(loc)) {
                    robotInfos[52] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 52:
                if (robotInfos[51] != null && robotInfos[51].getLocation().equals(loc)) {
                    robotInfos[51] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 51:
                if (robotInfos[50] != null && robotInfos[50].getLocation().equals(loc)) {
                    robotInfos[50] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 50:
                if (robotInfos[49] != null && robotInfos[49].getLocation().equals(loc)) {
                    robotInfos[49] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 49:
                if (robotInfos[48] != null && robotInfos[48].getLocation().equals(loc)) {
                    robotInfos[48] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 48:
                if (robotInfos[47] != null && robotInfos[47].getLocation().equals(loc)) {
                    robotInfos[47] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 47:
                if (robotInfos[46] != null && robotInfos[46].getLocation().equals(loc)) {
                    robotInfos[46] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 46:
                if (robotInfos[45] != null && robotInfos[45].getLocation().equals(loc)) {
                    robotInfos[45] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 45:
                if (robotInfos[44] != null && robotInfos[44].getLocation().equals(loc)) {
                    robotInfos[44] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 44:
                if (robotInfos[43] != null && robotInfos[43].getLocation().equals(loc)) {
                    robotInfos[43] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 43:
                if (robotInfos[42] != null && robotInfos[42].getLocation().equals(loc)) {
                    robotInfos[42] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 42:
                if (robotInfos[41] != null && robotInfos[41].getLocation().equals(loc)) {
                    robotInfos[41] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 41:
                if (robotInfos[40] != null && robotInfos[40].getLocation().equals(loc)) {
                    robotInfos[40] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 40:
                if (robotInfos[39] != null && robotInfos[39].getLocation().equals(loc)) {
                    robotInfos[39] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 39:
                if (robotInfos[38] != null && robotInfos[38].getLocation().equals(loc)) {
                    robotInfos[38] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 38:
                if (robotInfos[37] != null && robotInfos[37].getLocation().equals(loc)) {
                    robotInfos[37] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 37:
                if (robotInfos[36] != null && robotInfos[36].getLocation().equals(loc)) {
                    robotInfos[36] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 36:
                if (robotInfos[35] != null && robotInfos[35].getLocation().equals(loc)) {
                    robotInfos[35] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 35:
                if (robotInfos[34] != null && robotInfos[34].getLocation().equals(loc)) {
                    robotInfos[34] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 34:
                if (robotInfos[33] != null && robotInfos[33].getLocation().equals(loc)) {
                    robotInfos[33] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 33:
                if (robotInfos[32] != null && robotInfos[32].getLocation().equals(loc)) {
                    robotInfos[32] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 32:
                if (robotInfos[31] != null && robotInfos[31].getLocation().equals(loc)) {
                    robotInfos[31] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 31:
                if (robotInfos[30] != null && robotInfos[30].getLocation().equals(loc)) {
                    robotInfos[30] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 30:
                if (robotInfos[29] != null && robotInfos[29].getLocation().equals(loc)) {
                    robotInfos[29] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 29:
                if (robotInfos[28] != null && robotInfos[28].getLocation().equals(loc)) {
                    robotInfos[28] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 28:
                if (robotInfos[27] != null && robotInfos[27].getLocation().equals(loc)) {
                    robotInfos[27] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 27:
                if (robotInfos[26] != null && robotInfos[26].getLocation().equals(loc)) {
                    robotInfos[26] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 26:
                if (robotInfos[25] != null && robotInfos[25].getLocation().equals(loc)) {
                    robotInfos[25] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 25:
                if (robotInfos[24] != null && robotInfos[24].getLocation().equals(loc)) {
                    robotInfos[24] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 24:
                if (robotInfos[23] != null && robotInfos[23].getLocation().equals(loc)) {
                    robotInfos[23] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 23:
                if (robotInfos[22] != null && robotInfos[22].getLocation().equals(loc)) {
                    robotInfos[22] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 22:
                if (robotInfos[21] != null && robotInfos[21].getLocation().equals(loc)) {
                    robotInfos[21] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 21:
                if (robotInfos[20] != null && robotInfos[20].getLocation().equals(loc)) {
                    robotInfos[20] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 20:
                if (robotInfos[19] != null && robotInfos[19].getLocation().equals(loc)) {
                    robotInfos[19] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 19:
                if (robotInfos[18] != null && robotInfos[18].getLocation().equals(loc)) {
                    robotInfos[18] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 18:
                if (robotInfos[17] != null && robotInfos[17].getLocation().equals(loc)) {
                    robotInfos[17] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 17:
                if (robotInfos[16] != null && robotInfos[16].getLocation().equals(loc)) {
                    robotInfos[16] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 16:
                if (robotInfos[15] != null && robotInfos[15].getLocation().equals(loc)) {
                    robotInfos[15] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 15:
                if (robotInfos[14] != null && robotInfos[14].getLocation().equals(loc)) {
                    robotInfos[14] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 14:
                if (robotInfos[13] != null && robotInfos[13].getLocation().equals(loc)) {
                    robotInfos[13] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 13:
                if (robotInfos[12] != null && robotInfos[12].getLocation().equals(loc)) {
                    robotInfos[12] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 12:
                if (robotInfos[11] != null && robotInfos[11].getLocation().equals(loc)) {
                    robotInfos[11] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 11:
                if (robotInfos[10] != null && robotInfos[10].getLocation().equals(loc)) {
                    robotInfos[10] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 10:
                if (robotInfos[9] != null && robotInfos[9].getLocation().equals(loc)) {
                    robotInfos[9] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 9:
                if (robotInfos[8] != null && robotInfos[8].getLocation().equals(loc)) {
                    robotInfos[8] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 8:
                if (robotInfos[7] != null && robotInfos[7].getLocation().equals(loc)) {
                    robotInfos[7] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 7:
                if (robotInfos[6] != null && robotInfos[6].getLocation().equals(loc)) {
                    robotInfos[6] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 6:
                if (robotInfos[5] != null && robotInfos[5].getLocation().equals(loc)) {
                    robotInfos[5] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 5:
                if (robotInfos[4] != null && robotInfos[4].getLocation().equals(loc)) {
                    robotInfos[4] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 4:
                if (robotInfos[3] != null && robotInfos[3].getLocation().equals(loc)) {
                    robotInfos[3] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 3:
                if (robotInfos[2] != null && robotInfos[2].getLocation().equals(loc)) {
                    robotInfos[2] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 2:
                if (robotInfos[1] != null && robotInfos[1].getLocation().equals(loc)) {
                    robotInfos[1] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            case 1:
                if (robotInfos[0] != null && robotInfos[0].getLocation().equals(loc)) {
                    robotInfos[0] = Globals.RC.senseRobotAtLocation(loc);
                    return;
                }
            default:
                return;
        }
    }

    public void updateRobotInfo(int id) throws GameActionException {
        switch (get().length) {
            case 81: // entire rat king vision radius
                if (robotInfos[80] != null && robotInfos[80].getID() == id) {
                    robotInfos[80] = Globals.RC.senseRobot(id);
                    return;
                }
            case 80:
                if (robotInfos[79] != null && robotInfos[79].getID() == id) {
                    robotInfos[79] = Globals.RC.senseRobot(id);
                    return;
                }
            case 79:
                if (robotInfos[78] != null && robotInfos[78].getID() == id) {
                    robotInfos[78] = Globals.RC.senseRobot(id);
                    return;
                }
            case 78:
                if (robotInfos[77] != null && robotInfos[77].getID() == id) {
                    robotInfos[77] = Globals.RC.senseRobot(id);
                    return;
                }
            case 77:
                if (robotInfos[76] != null && robotInfos[76].getID() == id) {
                    robotInfos[76] = Globals.RC.senseRobot(id);
                    return;
                }
            case 76:
                if (robotInfos[75] != null && robotInfos[75].getID() == id) {
                    robotInfos[75] = Globals.RC.senseRobot(id);
                    return;
                }
            case 75:
                if (robotInfos[74] != null && robotInfos[74].getID() == id) {
                    robotInfos[74] = Globals.RC.senseRobot(id);
                    return;
                }
            case 74:
                if (robotInfos[73] != null && robotInfos[73].getID() == id) {
                    robotInfos[73] = Globals.RC.senseRobot(id);
                    return;
                }
            case 73:
                if (robotInfos[72] != null && robotInfos[72].getID() == id) {
                    robotInfos[72] = Globals.RC.senseRobot(id);
                    return;
                }
            case 72:
                if (robotInfos[71] != null && robotInfos[71].getID() == id) {
                    robotInfos[71] = Globals.RC.senseRobot(id);
                    return;
                }
            case 71:
                if (robotInfos[70] != null && robotInfos[70].getID() == id) {
                    robotInfos[70] = Globals.RC.senseRobot(id);
                    return;
                }
            case 70:
                if (robotInfos[69] != null && robotInfos[69].getID() == id) {
                    robotInfos[69] = Globals.RC.senseRobot(id);
                    return;
                }
            case 69:
                if (robotInfos[68] != null && robotInfos[68].getID() == id) {
                    robotInfos[68] = Globals.RC.senseRobot(id);
                    return;
                }
            case 68:
                if (robotInfos[67] != null && robotInfos[67].getID() == id) {
                    robotInfos[67] = Globals.RC.senseRobot(id);
                    return;
                }
            case 67:
                if (robotInfos[66] != null && robotInfos[66].getID() == id) {
                    robotInfos[66] = Globals.RC.senseRobot(id);
                    return;
                }
            case 66:
                if (robotInfos[65] != null && robotInfos[65].getID() == id) {
                    robotInfos[65] = Globals.RC.senseRobot(id);
                    return;
                }
            case 65:
                if (robotInfos[64] != null && robotInfos[64].getID() == id) {
                    robotInfos[64] = Globals.RC.senseRobot(id);
                    return;
                }
            case 64:
                if (robotInfos[63] != null && robotInfos[63].getID() == id) {
                    robotInfos[63] = Globals.RC.senseRobot(id);
                    return;
                }
            case 63:
                if (robotInfos[62] != null && robotInfos[62].getID() == id) {
                    robotInfos[62] = Globals.RC.senseRobot(id);
                    return;
                }
            case 62:
                if (robotInfos[61] != null && robotInfos[61].getID() == id) {
                    robotInfos[61] = Globals.RC.senseRobot(id);
                    return;
                }
            case 61:
                if (robotInfos[60] != null && robotInfos[60].getID() == id) {
                    robotInfos[60] = Globals.RC.senseRobot(id);
                    return;
                }
            case 60:
                if (robotInfos[59] != null && robotInfos[59].getID() == id) {
                    robotInfos[59] = Globals.RC.senseRobot(id);
                    return;
                }
            case 59:
                if (robotInfos[58] != null && robotInfos[58].getID() == id) {
                    robotInfos[58] = Globals.RC.senseRobot(id);
                    return;
                }
            case 58:
                if (robotInfos[57] != null && robotInfos[57].getID() == id) {
                    robotInfos[57] = Globals.RC.senseRobot(id);
                    return;
                }
            case 57:
                if (robotInfos[56] != null && robotInfos[56].getID() == id) {
                    robotInfos[56] = Globals.RC.senseRobot(id);
                    return;
                }
            case 56:
                if (robotInfos[55] != null && robotInfos[55].getID() == id) {
                    robotInfos[55] = Globals.RC.senseRobot(id);
                    return;
                }
            case 55:
                if (robotInfos[54] != null && robotInfos[54].getID() == id) {
                    robotInfos[54] = Globals.RC.senseRobot(id);
                    return;
                }
            case 54:
                if (robotInfos[53] != null && robotInfos[53].getID() == id) {
                    robotInfos[53] = Globals.RC.senseRobot(id);
                    return;
                }
            case 53:
                if (robotInfos[52] != null && robotInfos[52].getID() == id) {
                    robotInfos[52] = Globals.RC.senseRobot(id);
                    return;
                }
            case 52:
                if (robotInfos[51] != null && robotInfos[51].getID() == id) {
                    robotInfos[51] = Globals.RC.senseRobot(id);
                    return;
                }
            case 51:
                if (robotInfos[50] != null && robotInfos[50].getID() == id) {
                    robotInfos[50] = Globals.RC.senseRobot(id);
                    return;
                }
            case 50:
                if (robotInfos[49] != null && robotInfos[49].getID() == id) {
                    robotInfos[49] = Globals.RC.senseRobot(id);
                    return;
                }
            case 49:
                if (robotInfos[48] != null && robotInfos[48].getID() == id) {
                    robotInfos[48] = Globals.RC.senseRobot(id);
                    return;
                }
            case 48:
                if (robotInfos[47] != null && robotInfos[47].getID() == id) {
                    robotInfos[47] = Globals.RC.senseRobot(id);
                    return;
                }
            case 47:
                if (robotInfos[46] != null && robotInfos[46].getID() == id) {
                    robotInfos[46] = Globals.RC.senseRobot(id);
                    return;
                }
            case 46:
                if (robotInfos[45] != null && robotInfos[45].getID() == id) {
                    robotInfos[45] = Globals.RC.senseRobot(id);
                    return;
                }
            case 45:
                if (robotInfos[44] != null && robotInfos[44].getID() == id) {
                    robotInfos[44] = Globals.RC.senseRobot(id);
                    return;
                }
            case 44:
                if (robotInfos[43] != null && robotInfos[43].getID() == id) {
                    robotInfos[43] = Globals.RC.senseRobot(id);
                    return;
                }
            case 43:
                if (robotInfos[42] != null && robotInfos[42].getID() == id) {
                    robotInfos[42] = Globals.RC.senseRobot(id);
                    return;
                }
            case 42:
                if (robotInfos[41] != null && robotInfos[41].getID() == id) {
                    robotInfos[41] = Globals.RC.senseRobot(id);
                    return;
                }
            case 41:
                if (robotInfos[40] != null && robotInfos[40].getID() == id) {
                    robotInfos[40] = Globals.RC.senseRobot(id);
                    return;
                }
            case 40:
                if (robotInfos[39] != null && robotInfos[39].getID() == id) {
                    robotInfos[39] = Globals.RC.senseRobot(id);
                    return;
                }
            case 39:
                if (robotInfos[38] != null && robotInfos[38].getID() == id) {
                    robotInfos[38] = Globals.RC.senseRobot(id);
                    return;
                }
            case 38:
                if (robotInfos[37] != null && robotInfos[37].getID() == id) {
                    robotInfos[37] = Globals.RC.senseRobot(id);
                    return;
                }
            case 37:
                if (robotInfos[36] != null && robotInfos[36].getID() == id) {
                    robotInfos[36] = Globals.RC.senseRobot(id);
                    return;
                }
            case 36:
                if (robotInfos[35] != null && robotInfos[35].getID() == id) {
                    robotInfos[35] = Globals.RC.senseRobot(id);
                    return;
                }
            case 35:
                if (robotInfos[34] != null && robotInfos[34].getID() == id) {
                    robotInfos[34] = Globals.RC.senseRobot(id);
                    return;
                }
            case 34:
                if (robotInfos[33] != null && robotInfos[33].getID() == id) {
                    robotInfos[33] = Globals.RC.senseRobot(id);
                    return;
                }
            case 33:
                if (robotInfos[32] != null && robotInfos[32].getID() == id) {
                    robotInfos[32] = Globals.RC.senseRobot(id);
                    return;
                }
            case 32:
                if (robotInfos[31] != null && robotInfos[31].getID() == id) {
                    robotInfos[31] = Globals.RC.senseRobot(id);
                    return;
                }
            case 31:
                if (robotInfos[30] != null && robotInfos[30].getID() == id) {
                    robotInfos[30] = Globals.RC.senseRobot(id);
                    return;
                }
            case 30:
                if (robotInfos[29] != null && robotInfos[29].getID() == id) {
                    robotInfos[29] = Globals.RC.senseRobot(id);
                    return;
                }
            case 29:
                if (robotInfos[28] != null && robotInfos[28].getID() == id) {
                    robotInfos[28] = Globals.RC.senseRobot(id);
                    return;
                }
            case 28:
                if (robotInfos[27] != null && robotInfos[27].getID() == id) {
                    robotInfos[27] = Globals.RC.senseRobot(id);
                    return;
                }
            case 27:
                if (robotInfos[26] != null && robotInfos[26].getID() == id) {
                    robotInfos[26] = Globals.RC.senseRobot(id);
                    return;
                }
            case 26:
                if (robotInfos[25] != null && robotInfos[25].getID() == id) {
                    robotInfos[25] = Globals.RC.senseRobot(id);
                    return;
                }
            case 25:
                if (robotInfos[24] != null && robotInfos[24].getID() == id) {
                    robotInfos[24] = Globals.RC.senseRobot(id);
                    return;
                }
            case 24:
                if (robotInfos[23] != null && robotInfos[23].getID() == id) {
                    robotInfos[23] = Globals.RC.senseRobot(id);
                    return;
                }
            case 23:
                if (robotInfos[22] != null && robotInfos[22].getID() == id) {
                    robotInfos[22] = Globals.RC.senseRobot(id);
                    return;
                }
            case 22:
                if (robotInfos[21] != null && robotInfos[21].getID() == id) {
                    robotInfos[21] = Globals.RC.senseRobot(id);
                    return;
                }
            case 21:
                if (robotInfos[20] != null && robotInfos[20].getID() == id) {
                    robotInfos[20] = Globals.RC.senseRobot(id);
                    return;
                }
            case 20:
                if (robotInfos[19] != null && robotInfos[19].getID() == id) {
                    robotInfos[19] = Globals.RC.senseRobot(id);
                    return;
                }
            case 19:
                if (robotInfos[18] != null && robotInfos[18].getID() == id) {
                    robotInfos[18] = Globals.RC.senseRobot(id);
                    return;
                }
            case 18:
                if (robotInfos[17] != null && robotInfos[17].getID() == id) {
                    robotInfos[17] = Globals.RC.senseRobot(id);
                    return;
                }
            case 17:
                if (robotInfos[16] != null && robotInfos[16].getID() == id) {
                    robotInfos[16] = Globals.RC.senseRobot(id);
                    return;
                }
            case 16:
                if (robotInfos[15] != null && robotInfos[15].getID() == id) {
                    robotInfos[15] = Globals.RC.senseRobot(id);
                    return;
                }
            case 15:
                if (robotInfos[14] != null && robotInfos[14].getID() == id) {
                    robotInfos[14] = Globals.RC.senseRobot(id);
                    return;
                }
            case 14:
                if (robotInfos[13] != null && robotInfos[13].getID() == id) {
                    robotInfos[13] = Globals.RC.senseRobot(id);
                    return;
                }
            case 13:
                if (robotInfos[12] != null && robotInfos[12].getID() == id) {
                    robotInfos[12] = Globals.RC.senseRobot(id);
                    return;
                }
            case 12:
                if (robotInfos[11] != null && robotInfos[11].getID() == id) {
                    robotInfos[11] = Globals.RC.senseRobot(id);
                    return;
                }
            case 11:
                if (robotInfos[10] != null && robotInfos[10].getID() == id) {
                    robotInfos[10] = Globals.RC.senseRobot(id);
                    return;
                }
            case 10:
                if (robotInfos[9] != null && robotInfos[9].getID() == id) {
                    robotInfos[9] = Globals.RC.senseRobot(id);
                    return;
                }
            case 9:
                if (robotInfos[8] != null && robotInfos[8].getID() == id) {
                    robotInfos[8] = Globals.RC.senseRobot(id);
                    return;
                }
            case 8:
                if (robotInfos[7] != null && robotInfos[7].getID() == id) {
                    robotInfos[7] = Globals.RC.senseRobot(id);
                    return;
                }
            case 7:
                if (robotInfos[6] != null && robotInfos[6].getID() == id) {
                    robotInfos[6] = Globals.RC.senseRobot(id);
                    return;
                }
            case 6:
                if (robotInfos[5] != null && robotInfos[5].getID() == id) {
                    robotInfos[5] = Globals.RC.senseRobot(id);
                    return;
                }
            case 5:
                if (robotInfos[4] != null && robotInfos[4].getID() == id) {
                    robotInfos[4] = Globals.RC.senseRobot(id);
                    return;
                }
            case 4:
                if (robotInfos[3] != null && robotInfos[3].getID() == id) {
                    robotInfos[3] = Globals.RC.senseRobot(id);
                    return;
                }
            case 3:
                if (robotInfos[2] != null && robotInfos[2].getID() == id) {
                    robotInfos[2] = Globals.RC.senseRobot(id);
                    return;
                }
            case 2:
                if (robotInfos[1] != null && robotInfos[1].getID() == id) {
                    robotInfos[1] = Globals.RC.senseRobot(id);
                    return;
                }
            case 1:
                if (robotInfos[0] != null && robotInfos[0].getID() == id) {
                    robotInfos[0] = Globals.RC.senseRobot(id);
                    return;
                }
            default:
                return;
        }
    }
}
