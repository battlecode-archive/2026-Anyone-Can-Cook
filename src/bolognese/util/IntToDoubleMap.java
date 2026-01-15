package bolognese.util;

public class IntToDoubleMap extends GenericMap {
    public IntToDoubleMap() {
        super(2, 8);
    }

    public static String encodeKey(int key) {
        Debugger.showClock("Encode key start");
        String s = new StringBuilder().append(Character.MAX_VALUE).append((char) key)
                .toString();
        Debugger.showClock("Encode key end");
        return s;
    }

    public static String encodeVal(double val) {
        Debugger.showClock("Encode val start");
        String s = String.format("%.6f", val);
        Debugger.showClock("Encoded val end");
        return s;
    }

    public double put(int key, double val) {
        putInternal(encodeKey(key), encodeVal(val));
        return val; // For convenience, return the value
    }

    // Returns 0 if not found
    public double get(int key) {
        int start = getInternal(encodeKey(key));
        if (start == -1) {
            return 0;
        }
        return Double.parseDouble(data.substring(start, start + 8));
    }
}
