package erbazzone.impl.cached;

import battlecode.common.*;

import erbazzone.impl.*;

public final class CachedMapInfoArray implements Cached<MapInfo[]> {
    private MapInfo[] mapInfos;

    public void reset() {
        mapInfos = null;
        get(); // Just reload by force TODO: whatever fix this
    }

    public MapInfo[] get() {
        if (mapInfos == null) {
            mapInfos = Globals.RC.senseNearbyMapInfos();
            if (Globals.RC.getType().isBabyRatType()) {
                for (int i = mapInfos.length; --i >= 0;) {
                    MapLocation loc = mapInfos[i].getMapLocation();
                    Globals.enemyRatKings.remove(loc);
                    Globals.allyBabyRats.remove(loc);
                    Globals.enemyBabyRats.remove(loc);
                    Globals.enemyCats.remove(loc);
                }
            }
        }
        return mapInfos;
    }

    public boolean isCached() {
        return mapInfos != null;
    }

    public void updateMapInfo(MapLocation loc) throws GameActionException {
        switch (get().length) {
            case 81: // entire rat king vision radius
                if (mapInfos[80].getMapLocation().equals(loc)) {
                    mapInfos[80] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 80:
                if (mapInfos[79].getMapLocation().equals(loc)) {
                    mapInfos[79] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 79:
                if (mapInfos[78].getMapLocation().equals(loc)) {
                    mapInfos[78] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 78:
                if (mapInfos[77].getMapLocation().equals(loc)) {
                    mapInfos[77] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 77:
                if (mapInfos[76].getMapLocation().equals(loc)) {
                    mapInfos[76] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 76:
                if (mapInfos[75].getMapLocation().equals(loc)) {
                    mapInfos[75] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 75:
                if (mapInfos[74].getMapLocation().equals(loc)) {
                    mapInfos[74] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 74:
                if (mapInfos[73].getMapLocation().equals(loc)) {
                    mapInfos[73] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 73:
                if (mapInfos[72].getMapLocation().equals(loc)) {
                    mapInfos[72] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 72:
                if (mapInfos[71].getMapLocation().equals(loc)) {
                    mapInfos[71] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 71:
                if (mapInfos[70].getMapLocation().equals(loc)) {
                    mapInfos[70] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 70:
                if (mapInfos[69].getMapLocation().equals(loc)) {
                    mapInfos[69] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 69:
                if (mapInfos[68].getMapLocation().equals(loc)) {
                    mapInfos[68] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 68:
                if (mapInfos[67].getMapLocation().equals(loc)) {
                    mapInfos[67] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 67:
                if (mapInfos[66].getMapLocation().equals(loc)) {
                    mapInfos[66] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 66:
                if (mapInfos[65].getMapLocation().equals(loc)) {
                    mapInfos[65] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 65:
                if (mapInfos[64].getMapLocation().equals(loc)) {
                    mapInfos[64] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 64:
                if (mapInfos[63].getMapLocation().equals(loc)) {
                    mapInfos[63] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 63:
                if (mapInfos[62].getMapLocation().equals(loc)) {
                    mapInfos[62] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 62:
                if (mapInfos[61].getMapLocation().equals(loc)) {
                    mapInfos[61] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 61:
                if (mapInfos[60].getMapLocation().equals(loc)) {
                    mapInfos[60] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 60:
                if (mapInfos[59].getMapLocation().equals(loc)) {
                    mapInfos[59] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 59:
                if (mapInfos[58].getMapLocation().equals(loc)) {
                    mapInfos[58] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 58:
                if (mapInfos[57].getMapLocation().equals(loc)) {
                    mapInfos[57] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 57:
                if (mapInfos[56].getMapLocation().equals(loc)) {
                    mapInfos[56] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 56:
                if (mapInfos[55].getMapLocation().equals(loc)) {
                    mapInfos[55] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 55:
                if (mapInfos[54].getMapLocation().equals(loc)) {
                    mapInfos[54] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 54:
                if (mapInfos[53].getMapLocation().equals(loc)) {
                    mapInfos[53] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 53:
                if (mapInfos[52].getMapLocation().equals(loc)) {
                    mapInfos[52] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 52:
                if (mapInfos[51].getMapLocation().equals(loc)) {
                    mapInfos[51] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 51:
                if (mapInfos[50].getMapLocation().equals(loc)) {
                    mapInfos[50] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 50:
                if (mapInfos[49].getMapLocation().equals(loc)) {
                    mapInfos[49] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 49:
                if (mapInfos[48].getMapLocation().equals(loc)) {
                    mapInfos[48] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 48:
                if (mapInfos[47].getMapLocation().equals(loc)) {
                    mapInfos[47] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 47:
                if (mapInfos[46].getMapLocation().equals(loc)) {
                    mapInfos[46] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 46:
                if (mapInfos[45].getMapLocation().equals(loc)) {
                    mapInfos[45] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 45:
                if (mapInfos[44].getMapLocation().equals(loc)) {
                    mapInfos[44] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 44:
                if (mapInfos[43].getMapLocation().equals(loc)) {
                    mapInfos[43] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 43:
                if (mapInfos[42].getMapLocation().equals(loc)) {
                    mapInfos[42] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 42:
                if (mapInfos[41].getMapLocation().equals(loc)) {
                    mapInfos[41] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 41:
                if (mapInfos[40].getMapLocation().equals(loc)) {
                    mapInfos[40] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 40:
                if (mapInfos[39].getMapLocation().equals(loc)) {
                    mapInfos[39] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 39:
                if (mapInfos[38].getMapLocation().equals(loc)) {
                    mapInfos[38] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 38:
                if (mapInfos[37].getMapLocation().equals(loc)) {
                    mapInfos[37] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 37:
                if (mapInfos[36].getMapLocation().equals(loc)) {
                    mapInfos[36] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 36:
                if (mapInfos[35].getMapLocation().equals(loc)) {
                    mapInfos[35] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 35:
                if (mapInfos[34].getMapLocation().equals(loc)) {
                    mapInfos[34] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 34:
                if (mapInfos[33].getMapLocation().equals(loc)) {
                    mapInfos[33] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 33:
                if (mapInfos[32].getMapLocation().equals(loc)) {
                    mapInfos[32] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 32:
                if (mapInfos[31].getMapLocation().equals(loc)) {
                    mapInfos[31] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 31:
                if (mapInfos[30].getMapLocation().equals(loc)) {
                    mapInfos[30] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 30:
                if (mapInfos[29].getMapLocation().equals(loc)) {
                    mapInfos[29] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 29:
                if (mapInfos[28].getMapLocation().equals(loc)) {
                    mapInfos[28] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 28:
                if (mapInfos[27].getMapLocation().equals(loc)) {
                    mapInfos[27] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 27:
                if (mapInfos[26].getMapLocation().equals(loc)) {
                    mapInfos[26] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 26:
                if (mapInfos[25].getMapLocation().equals(loc)) {
                    mapInfos[25] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 25:
                if (mapInfos[24].getMapLocation().equals(loc)) {
                    mapInfos[24] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 24:
                if (mapInfos[23].getMapLocation().equals(loc)) {
                    mapInfos[23] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 23:
                if (mapInfos[22].getMapLocation().equals(loc)) {
                    mapInfos[22] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 22:
                if (mapInfos[21].getMapLocation().equals(loc)) {
                    mapInfos[21] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 21:
                if (mapInfos[20].getMapLocation().equals(loc)) {
                    mapInfos[20] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 20:
                if (mapInfos[19].getMapLocation().equals(loc)) {
                    mapInfos[19] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 19:
                if (mapInfos[18].getMapLocation().equals(loc)) {
                    mapInfos[18] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 18:
                if (mapInfos[17].getMapLocation().equals(loc)) {
                    mapInfos[17] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 17:
                if (mapInfos[16].getMapLocation().equals(loc)) {
                    mapInfos[16] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 16:
                if (mapInfos[15].getMapLocation().equals(loc)) {
                    mapInfos[15] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 15:
                if (mapInfos[14].getMapLocation().equals(loc)) {
                    mapInfos[14] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 14:
                if (mapInfos[13].getMapLocation().equals(loc)) {
                    mapInfos[13] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 13:
                if (mapInfos[12].getMapLocation().equals(loc)) {
                    mapInfos[12] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 12:
                if (mapInfos[11].getMapLocation().equals(loc)) {
                    mapInfos[11] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 11:
                if (mapInfos[10].getMapLocation().equals(loc)) {
                    mapInfos[10] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 10:
                if (mapInfos[9].getMapLocation().equals(loc)) {
                    mapInfos[9] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 9:
                if (mapInfos[8].getMapLocation().equals(loc)) {
                    mapInfos[8] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 8:
                if (mapInfos[7].getMapLocation().equals(loc)) {
                    mapInfos[7] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 7:
                if (mapInfos[6].getMapLocation().equals(loc)) {
                    mapInfos[6] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 6:
                if (mapInfos[5].getMapLocation().equals(loc)) {
                    mapInfos[5] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 5:
                if (mapInfos[4].getMapLocation().equals(loc)) {
                    mapInfos[4] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 4:
                if (mapInfos[3].getMapLocation().equals(loc)) {
                    mapInfos[3] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 3:
                if (mapInfos[2].getMapLocation().equals(loc)) {
                    mapInfos[2] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 2:
                if (mapInfos[1].getMapLocation().equals(loc)) {
                    mapInfos[1] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            case 1:
                if (mapInfos[0].getMapLocation().equals(loc)) {
                    mapInfos[0] = Globals.RC.senseMapInfo(loc);
                    return;
                }
            default:
                return;
        }
    }
}
