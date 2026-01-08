package japaya_alpha.impl.subgoals;

import japaya_alpha.goals.*;

public final class FetchCheese extends SequentialGoal {
    FetchCheese() {
        super(new GetCheese(), new BringCheeseToKing());
    }
}
