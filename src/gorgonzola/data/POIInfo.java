package gorgonzola.data;

import gorgonzola.ArrayComms.POI;

public class POIInfo {
    public StringBuilder data = new StringBuilder();

    public boolean put(POI poi) {
        if (data.indexOf(poi.toString()) == -1) {
            data.append(poi.toString());
            return true;
        }
        return false;
    }

    public boolean contains(POI poi) {
        return (data.indexOf(poi.toString()) == -1);
    }
}
