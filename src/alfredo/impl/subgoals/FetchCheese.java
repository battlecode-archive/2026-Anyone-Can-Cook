package alfredo.impl.subgoals;

import alfredo.goals.*;

public final class FetchCheese extends SequentialGoal {
    FetchCheese() {
        super(new GetCheese(), new BringCheeseToKing());
    }
}
