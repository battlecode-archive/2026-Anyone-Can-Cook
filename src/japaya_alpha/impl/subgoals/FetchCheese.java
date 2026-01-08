package japaya_alpha.impl.subgoals;

import japaya_alpha.goals.*;
import japaya_alpha.impl.actions.*;

public final class FetchCheese extends SequentialGoal {
    FetchCheese() {
        super(new GetCheese(), new Goalify<>(new EndTurn()));
    }
}
