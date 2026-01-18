package bolognese.util;

public class IntSet {

    private StringBuilder data = new StringBuilder();

    public void put(int value) {
        String valStr = new StringBuilder().append((char) value).append(Character.MAX_VALUE).toString();
        if (data.indexOf(valStr) == -1) {
            data.append(valStr);
        }
    }

    public void remove(int value) {
        String valStr = new StringBuilder().append((char) value).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(valStr);
        if (index != -1) {
            data.delete(index, index + 2);
        }
    }

    public boolean contains(int value) {
        String valStr = new StringBuilder().append((char) value).append(Character.MAX_VALUE).toString();
        return data.indexOf(valStr) != -1;
    }

    public void reset() {
        data.setLength(0);
    }
}
