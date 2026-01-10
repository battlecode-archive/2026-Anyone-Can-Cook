package japaya_alpha.util;

public class FastIntIntMap {
    private StringBuilder data = new StringBuilder();

    public void put(int key, int val) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            data.append("{" + key + "|" + val + "}");
            return;
        } else {
            int end = data.indexOf("}", start);
            data.replace(data.indexOf("|", start) + 1, end, Integer.toString(val));
        }
    }

    public int get(int key) {
        int start = data.indexOf("{" + key + "|");
        if (start == -1) {
            return -1;
        } else {
            int end = data.indexOf("}", start);
            return Integer.parseInt(data.substring(data.indexOf("|", start) + 1, end));
        }
    }

    public void reset() {
        data.setLength(0);
    }

    // Returns the string in the form of "key,value".
    // Note the parentheses are removed.
    public String pop() {
        int index = data.lastIndexOf("{");
        if (index == -1) {
            return null;
        }
        String pair = data.substring(index + 1, data.length() - 1);
        data.delete(index, data.length());
        return pair;
    }
}
