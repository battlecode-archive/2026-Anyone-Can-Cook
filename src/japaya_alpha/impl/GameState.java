package japaya_alpha.impl;

/**
 * Bytecode-optimized placeholder for the environment state.
 * Stores data in a delimited string: |key:value|key:value|
 * Must return 
 */
public class GameState {

    public static final GameState GAMESTATE = new GameState();

    private GameState() {
        // initialize state here
    }

    // Maybe storing a list of booleans for different attributes of the game state isn't the worst idea...
    // Probably shouldn't rely on it too heavily either way
    private String data = "|";

    /**
     * Placeholder function. Does not need to be explicitly replaced
     * Sets a value in the state. If the key exists, it is replaced.
     * 
     * @param key   The state key.
     * @param value The value to store.
     */
    public void set(String key, Object value) {
        String entry = "|" + key + ":";
        int index = data.indexOf(entry);

        StringBuilder sb = new StringBuilder();
        if (index != -1) {
            int end = data.indexOf("|", index + 1);
            sb.append(data.substring(0, index));
            sb.append(entry).append(value);
            sb.append(data.substring(end));
        } else {
            sb.append(data).append(key).append(":").append(value).append("|");
        }
        data = sb.toString();
    }

    /**
     * Placeholder function. Does not need to be explicitly replaced
     * Retrieves a boolean value from the state.
     * 
     * @param key The key to check.
     * @return true if the value is explicitly "true".
     */
    public boolean getBoolean(String key) {
        String search = "|" + key + ":true|";
        return data.contains(search);
    }

    /**
     * NOT A PLACEHOLDER FUNCTION. Needs to be explicitly updated.
     * Retrieves the agent's current confidence in its knowledge of the game state.
     * Defaults to 1.0 if not set.
     * 
     * @return Confidence value between 0.0 and 1.0.
     */
    public double getConfidence() {
        String key = "|confidence:";
        int index = data.indexOf(key);
        if (index == -1)
            return 1.0;
        int end = data.indexOf("|", index + 1);
        String val = data.substring(index + key.length(), end);
        try {
            return Double.parseDouble(val);
        } catch (Exception e) {
            return 1.0;
        }
    }
}
