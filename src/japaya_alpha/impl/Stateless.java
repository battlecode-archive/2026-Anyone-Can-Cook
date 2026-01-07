package japaya_alpha.impl;

import japaya_alpha.impl.actions.*;

// This class holds a bunch of stateless static members.
// This allows us global reuse of the same instances, and since
// They are stateless, we can share an instance.
public class Stateless {
    // Stateless Goals / Actions
    public static Disintegrate disintegrate = new Disintegrate();
    public static EndTurn endTurn = new EndTurn();
}
