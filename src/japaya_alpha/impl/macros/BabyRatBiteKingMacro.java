package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.impl.Globals;
import japaya_alpha.util.Debugger;

public class BabyRatBiteKingMacro extends Macro {

    private int biteCheeseAmount = 0;

    public BabyRatBiteKingMacro() {
        super("movement", "action");
        // Attacking requires movement and action cooldown
    }

    @Override
    public void runImpl() throws GameActionException {
        // Move towards rat king
        MapLocation kingRatLocation = Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
        int kingRatId = Globals.getEnemyKingID(kingRatLocation);
        int kingRatHp = Globals.getEnemyKingHp(kingRatId);
        Globals.BUG_NAV.moveTo(kingRatLocation);

        // Bite
        biteCheeseAmount = 0;
        int globalCheese = Globals.RC.getAllCheese();

        // Pick cheese amount to cleanly kill
        for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + 4; ++d) {
            if (kingRatHp % d < 2) {
                biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                break;
            }
        }

        // Pick cheese amount to get king rat to exactly 50 health (1 shot by trap)
        if (kingRatHp > TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE
                && kingRatHp < TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE + 5) {
            biteCheeseAmount = (kingRatHp - 60) * (kingRatHp - 60);
        }

        // Pick a cheese amount to 1-shot, 2-shot, etc
        for (int i = 1; i < 4; ++i) {
            if ((kingRatHp / i - GameConstants.RAT_BITE_DAMAGE) * (kingRatHp / i - GameConstants.RAT_BITE_DAMAGE)
                    * i <= globalCheese) {
                biteCheeseAmount = (kingRatHp / i - GameConstants.RAT_BITE_DAMAGE)
                        * (kingRatHp / i - GameConstants.RAT_BITE_DAMAGE);
                break;
            }
        }

        //Have to add this line, otherwise the baby rats will try to attack the king rat's center tile (which is unreachable)
        kingRatLocation = kingRatLocation.add(kingRatLocation.directionTo(Globals.RC.getLocation()));
        Debugger.appendDebugString("Attempting to bite "+kingRatLocation+" with "+biteCheeseAmount+" cheese");
        if (Globals.RC.canAttack(kingRatLocation, biteCheeseAmount)) {
            Globals.RC.attack(kingRatLocation, biteCheeseAmount);
        }
    }

    @Override
    public void updateCost() {
        if (Globals.getEnemyRatKings().isEmpty()) {
            this.cost.values[0] = Integer.MAX_VALUE;
        } else {
            this.cost.values[0] = Globals.FASTMATH.chebyshevDistance(Globals.RC.getLocation(),
                    Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation()));
            this.cost.values[1] = biteCheeseAmount;
        }
    }

    @Override
    public void updateRisk() {
        // For now, no risk

        // Analyze the immediate surroundings for threats
        // Compare threats against current hp and number of allies
    }

    @Override
    public String toString() {
        return "Macro{" + "BabyRatBiteKingMacro" +
                "cost=" + cost.values[0] + cost.values[1] +
                ", risk=" + risk.values[0] + risk.values[1] +
                ", tags=" + tags +
                '}';
    }

}
