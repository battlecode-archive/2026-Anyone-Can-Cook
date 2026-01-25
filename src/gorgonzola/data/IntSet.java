package gorgonzola.data;

public class IntSet {
    private StringBuilder data = new StringBuilder();

    public void put(int val) {
        String valStr = new StringBuilder().append((char) val).append(Character.MAX_VALUE).toString();
        int index = data.indexOf(valStr);
        if (index == -1) {
            data.append(valStr);
        }
    }

    public boolean contains(int val) {
        String valStr = new StringBuilder().append((char) val).append(Character.MAX_VALUE).toString();
        return data.indexOf(valStr) != -1;
    }
}
