package carbonara.util;

public class IntToDoubleMap extends GenericMap {
    public IntToDoubleMap() {
        super(2, 8);
    }

    public static String encodeKey(int key) {
        return new StringBuilder().append(Character.MAX_VALUE).append((char) key)
                .toString();
    }

    public static String encodeVal(double val) {
        return String.format("%.6f", val);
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
