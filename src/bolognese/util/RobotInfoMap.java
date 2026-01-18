package bolognese.util;

import battlecode.common.*;

import bolognese.impl.*;

public class RobotInfoMap {

    public int size() {
        return data.length() / 7;
    }

    public FastSpatialStorage getSpatialStorage() throws GameActionException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length(); i++) {
            sb.append((int) data.charAt(i)).append(" ");
        }
        Debugger.info(sb.toString());
        FastSpatialStorage storage = new FastSpatialStorage(size());
        for (int i = data.length() + 2; (i -= 7) >= 0;) {
            storage.add(data.charAt(i), data.charAt(i + 1));
        }
        return storage;
    }

    public FastSpatialStorage getInRangeUnderHealth(MapLocation loc, int radius, int health) {
        FastSpatialStorage storage = new FastSpatialStorage(size());
        for (int i = data.length() + 2; (i -= 7) >= 0;) {
            int x = data.charAt(i);
            int y = data.charAt(i + 1);
            if (data.charAt(i + 5) <= health && Globals.FASTMATH.chebyshevDistance(loc.x, loc.y, x, y) <= radius) {
                storage.add(x, y);
            }
        }
        return storage;
    }

    public int getNumInRangeUnderHealth(MapLocation loc, int radius, int health) {
        int count = 0;
        for (int i = data.length() + 2; (i -= 7) >= 0;) {
            int x = data.charAt(i);
            int y = data.charAt(i + 1);
            if (data.charAt(i + 5) <= health && Globals.FASTMATH.chebyshevDistance(loc.x, loc.y, x, y) <= radius) {
                ++count;
            }
        }
        return count;
    }

    public int getNumInRangeSq(MapLocation loc, int radiusSq) {
        int count = 0;
        for (int i = data.length() + 2; (i -= 7) >= 0;) {
            int x = data.charAt(i);
            int y = data.charAt(i + 1);
            if ((int) (Math.pow(x - loc.x, 2) + Math.pow(y - loc.y, 2)) <= radiusSq) {
                ++count;
            }
        }
        return count;
    }

    public Direction getDir(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            return null;
        }
        return Direction.values()[data.charAt(index + 6)];
    }

    public Direction getDir(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        int index = data.indexOf(locStr);
        if (index == -1) {
            return null;
        }
        return Direction.values()[data.charAt(index + 5)];
    }

    public int getHP(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index + 5);
    }

    public int getHP(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        int index = data.indexOf(locStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index + 4);
    }

    public int getLastUpdate(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index + 4);
    }

    public int getLastUpdate(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        int index = data.indexOf(locStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index + 3);
    }

    public MapLocation getLoc(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            return null;
        }
        return new MapLocation(data.charAt(index + 2), data.charAt(index + 3));
    }

    public int getID(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        int index = data.indexOf(locStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index - 1);
    }

    public boolean contains(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        return data.indexOf(locStr) != -1;
    }

    public boolean contains(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        return data.indexOf(keyStr) != -1;
    }

    private final StringBuilder data = new StringBuilder();

    public void update(RobotInfo info) {
        update(info.getID(), info.getLocation(), Globals.RC.getRoundNum(), info.getHealth(), info.getDirection());
    }

    public void update(int id, MapLocation loc, int round, int hp, Direction direction) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            data.append(keyStr).append((char) loc.x).append((char) loc.y).append((char) round)
                    .append((char) hp).append((char) direction.ordinal());
        } else {
            data.replace(index + 2, index + 7,
                    new StringBuilder().append((char) loc.x).append((char) loc.y)
                            .append((char) round).append((char) hp).append((char) direction.ordinal()).toString());
        }
    }

    // If we don't know the HP
    public void update(int id, MapLocation loc, int round) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            data.append(keyStr).append((char) loc.x).append((char) loc.y).append((char) round)
                    .append((char) 500).append((char) Direction.CENTER.ordinal()); // Assume a health of 500 TODO:
                                                                                   // Account for king vs cat
        } else {
            data.replace(index + 2, index + 5,
                    new StringBuilder().append((char) loc.x).append((char) loc.y)
                            .append((char) round).toString());
        }
    }

    public void remove(MapLocation loc) {
        String locStr = new StringBuilder().append(Character.MAX_VALUE).append((char) loc.x).append((char) loc.y)
                .toString();
        int index;
        while ((index = data.indexOf(locStr)) != -1) {
            data.delete(index - 1, index + 6);
        }
    }

    public void remove(int id) {
        id &= 0b111111;
        String keyStr = new StringBuilder().append((char) id).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index != -1) {
            data.delete(index, index + 7);
        }
    }
}
