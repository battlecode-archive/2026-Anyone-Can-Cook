package gorgonzola.data;

public class IntMap {
    private StringBuilder data = new StringBuilder();

    public int put(int key, int val) {
        String keyStr = new StringBuilder().append((char) key).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            data.append(keyStr).append((char) val);
            return val;
        }
        data.setCharAt(index + 2, (char) val);
        return val;
    }

    public int get(int key) {
        String keyStr = new StringBuilder().append((char) key).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(keyStr);
        if (index == -1) {
            return -1;
        }
        return data.charAt(index + 2);
    }

    public boolean contains(int key) {
        String keyStr = new StringBuilder().append((char) key).append(Character.MAX_VALUE).toString();
        return data.indexOf(keyStr) != -1;
    }

    public int size() {
        return data.length() / 3;
    }

    public int keyAt(int index) {
        return data.charAt(index * 3);
    }

    public int valAt(int index) {
        return data.charAt(index * 3 + 2);
    }

    public void reset() {
        data.setLength(0);
    }
}
