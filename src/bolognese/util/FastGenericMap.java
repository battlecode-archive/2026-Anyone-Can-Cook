package bolognese.util;

/**
 * A generic class for mapping keys to values using a stringbuilder.
 *
 * Requirements:
 * - Fixed key and value lengths
 */
public abstract class FastGenericMap {
    private final StringBuilder data;

    private final int KEY_LENGTH;
    private final int VALUE_LENGTH;

    private final int ENTRY_LENGTH;

    public FastGenericMap(int keyLength, int valueLength) {
        data = new StringBuilder();
        KEY_LENGTH = keyLength;
        VALUE_LENGTH = valueLength;
        ENTRY_LENGTH = KEY_LENGTH + VALUE_LENGTH;
    }

    protected final void putInternal(String key, String value) {
        int index = data.indexOf(key);
        if (index == -1) {
            data.append(key + value);
        }
        data.replace(index + KEY_LENGTH, index + ENTRY_LENGTH, value);
    }

    protected final String getInternal(String key) {
        int index = data.indexOf(key);
        if (index == -1) {
            return null;
        }
        return data.substring(index + KEY_LENGTH, index + ENTRY_LENGTH);
    }

}
