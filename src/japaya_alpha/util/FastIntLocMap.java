package japaya_alpha.util;

import battlecode.common.*;

// We can only use ascii values greater than max location value (59)
//
//      { - 123
//      | - 61
//      } - 125
//
// This keeps us safe from dev shenanagins as well
public class FastIntLocMap {
    public StringBuilder data = new StringBuilder();

    public class Iterator {
        Iterator(FastIntLocMap map) {
            this.sb = map.data;
        }

        int index = 0;
        StringBuilder sb;

        public boolean isValid() {
            return index != -1 && index < sb.length();
        }

        public void increment() {
            if (isValid()) {
                this.index = sb.indexOf("{", this.index + 1);
            }
        }

        public int getKey() {
            if (!isValid()) {
                return -1;
            }
            return Integer.parseInt(this.sb.substring(this.index + 1, this.sb.indexOf("|", this.index)));
        }

        public MapLocation getValue() {
            if (!isValid()) {
                return null;
            }
            int delim = this.sb.indexOf("|", this.index);
            return new MapLocation((int) this.sb.charAt(delim + 1), (int) this.sb.charAt(delim + 2));
        }
    }

    public Iterator getIterator() {
        return new Iterator(this);
    }

    public class Iterator {
        Iterator(FastIntLocMap map) {
            this.sb = map.data;
        }

        int index = 0;
        StringBuilder sb;

        public boolean isValid() {
            return index != -1 && index < sb.length();
        }

        public void increment() {
            if (isValid()) {
                this.index = sb.indexOf("{", this.index);
            }
        }

        public int getKey() {
            if (!isValid()) {
                return -1;
            }
            return Integer.parseInt(this.sb.substring(this.index + 1, this.sb.indexOf("|", this.index)));
        }

        public MapLocation getValue() {
            if (!isValid()) {
                return null;
            }
            int delim = this.sb.indexOf("|", this.index);
            return new MapLocation((int) this.sb.charAt(delim + 1), (int) this.sb.charAt(delim + 2));
        }
    }

    public Iterator getIterator() {
        return new Iterator(this);
    }

    public void put(int key, MapLocation val) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            data.append("{" + key + "|" + (char) val.x + (char) val.y + "}");
            return;
        } else {
            int end = data.indexOf("}", start);
            data.replace(data.indexOf("|", start) + 1, end, "" + (char) val.x + (char) val.y);
        }
    }

    public MapLocation get(int key) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            return null;
        } else {
            int end = data.indexOf("}", start);
            return new MapLocation((int) data.charAt(end - 2), (int) data.charAt(end - 1));
        }
    }

    public int getInverse(MapLocation loc) {
        int end = data.indexOf("|" + (char) loc.x + (char) loc.y + "}");
        if (end == -1) {
            return -1;
        }
        int start = data.lastIndexOf("{", end);
        return Integer.parseInt(data.substring(start + 1, end));
    }

    public void reset() {
        data.setLength(0);
    }
}
