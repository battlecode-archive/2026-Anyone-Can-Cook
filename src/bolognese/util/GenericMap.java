package bolognese.util;

import bolognese.impl.*;

/**
 * A generic class for mapping keys to values using a stringbuilder.
 *
 * Requirements:
 * - Fixed key and value lengths
 * - Using a key with a delimiter isthe responsibility of the caller.
 * Character.MAX_VALUE is recommended.
 */
public abstract class GenericMap {
    /**
     * The internal string builder used to store the data
     */
    protected final StringBuilder data = new StringBuilder();

    /**
     * The length of the key
     */
    protected final int KEY_LENGTH;

    /**
     * The length of the value
     */
    protected final int VALUE_LENGTH;

    /**
     * The length of the full entry
     */
    protected final int ENTRY_LENGTH;

    /**
     * Constructs a GenericMap with the given set key and value lengths
     */
    protected GenericMap(int keyLength, int valueLength) {
        KEY_LENGTH = keyLength;
        VALUE_LENGTH = valueLength;
        ENTRY_LENGTH = KEY_LENGTH + VALUE_LENGTH;
    }

    /**
     * Puts the given key / value pair in the map. Will replace an existing value
     */
    protected final void putInternal(String key, String value) {
        Debugger.showClock("Put internal start");
        int index = data.indexOf(key);
        if (index == -1) {
            Debugger.showClock("Put internal end");
            data.append(key).append(value);
            return;
        }
        data.replace(index + KEY_LENGTH, index + ENTRY_LENGTH, value);
        Debugger.showClock("Put internal end");
    }

    /**
     * Returns the index of the value in the data string builder
     */
    protected final int getInternal(String key) {
        int index = data.indexOf(key);
        if (index == -1) {
            return -1;
        }
        return index + KEY_LENGTH;
    }

    /**
     * Returns the size of the map
     */
    public final int size() {
        return data.length() / ENTRY_LENGTH;
    }
}
