package japaya_alpha.goalplans;

import battlecode.common.*;

/**
 * Holds a list of macros to be executed by the agent.
 * Handles merging logic with priority and cost/risk constraints.
 */
public class GoalPlan {
    private Macro[] macros;
    private int count;

    /**
     * Initializes an empty goal plan.
     */
    public GoalPlan() {
        this.macros = new Macro[10]; // Initial capacity
        this.count = 0;
    }

    /**
     * Initializes an empty goal plan.
     */
    public GoalPlan(int count) {
        this.macros = new Macro[count]; // Initial capacity
        this.count = 0;
    }

    /**
     * Adds an macro to the end of the current plan.
     * 
     * @param macro The macro to add.
     */
    public void addMacro(Macro macro) {
        if (count == macros.length) {
            Macro[] next = new Macro[macros.length * 2];
            System.arraycopy(macros, 0, next, 0, macros.length);
            macros = next;
        }
        macros[count++] = macro;
    }

    /**
     * Returns a copy of the macro list.
     * 
     * @return Array of macros in the plan.
     */
    public Macro[] getMacros() {
        Macro[] result = new Macro[count];
        System.arraycopy(macros, 0, result, 0, count);
        return result;
    }

    /**
     * runImpl
     */
    public void runImpl() throws GameActionException {
        if (count == 0)
            return;
        macros[0].runImpl();
    }

    /** @return The total cost of all macros in the plan. */
    public Cost getTotalCost() {
        if (count == 0)
            return new Cost(0);
        Cost total = macros[0].getCost().copy();
        for (int i = 1; i < count; i++) {
            total.add(macros[i].getCost());
        }
        return total;
    }

    /** @return The total risk level of all macros in the plan. */
    public Cost getTotalRisk() {
        if (count == 0)
            return new Cost(0);
        Cost total = macros[0].getRisk().copy();
        for (int i = 1; i < count; i++) {
            total.add(macros[i].getRisk());
        }
        return total;
    }

    /**
     * Appends another plan into this one.
     * 
     * @param other The secondary plan to merge.
     */
    public void append(GoalPlan other) {
        for (Macro secondary : other.macros) {
            this.addMacro(secondary);
        }
    }

    /**
     * Merges another plan by interleaving its macros with proper
     * chronological alignment.
     * Used for branching/hedging where secondary macros should happen in
     * parallel
     * with primary ones, rather than appended at the end.
     * 
     * @param other      Secondary plan to interleave.
     * @param costBudget Budget for secondary macros.
     * @param riskBudget Budget for secondary macros.
     */
    public void merge(GoalPlan other, Cost costBudget, Cost riskBudget) {
        Macro[] primaryArr = this.getMacros();
        Macro[] secondaryArr = other.getMacros();

        // Reset this plan to rebuild it interleaved
        this.count = 0;
        this.macros = new Macro[primaryArr.length + secondaryArr.length];

        Cost currentAddedCost = new Cost(costBudget.values.length);
        Cost currentAddedRisk = new Cost(riskBudget.values.length);

        int idxP = 0;
        int idxS = 0;

        while (idxP < primaryArr.length || idxS < secondaryArr.length) {
            // 1. Add Primary macro for this "tick"
            if (idxP < primaryArr.length) {
                this.addMacro(primaryArr[idxP++]);
            }

            // 2. Try to add Secondary macro for this "tick"
            if (idxS < secondaryArr.length) {
                Macro sec = secondaryArr[idxS];
                boolean canAdd = false;

                // Check compatibility with ALL macros currently in the plan
                // (This ensures we don't break previous commitments)
                boolean compatible = true;
                for (int i = 0; i < count; i++) {
                    if (!sec.isCompatibleWith(macros[i])) {
                        compatible = false;
                        break;
                    }
                }

                if (compatible) {
                    // Free parallel macro
                    canAdd = true;
                } else {
                    // Check budget
                    Cost nextCost = currentAddedCost.copy();
                    nextCost.add(sec.getCost());
                    Cost nextRisk = currentAddedRisk.copy();
                    nextRisk.add(sec.getRisk());

                    if (nextCost.fitsIn(costBudget) && nextRisk.fitsIn(riskBudget)) {
                        currentAddedCost = nextCost;
                        currentAddedRisk = nextRisk;
                        canAdd = true;
                    }
                }

                if (canAdd) {
                    this.addMacro(sec);
                    idxS++;
                } else {
                    // If we can't add this one, we stop adding secondary macros
                    // (Maintaining order of secondary plan is crucial)
                    break;
                }
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("GoalPlan{[");
        for (int i = 0; i < macros.length; i++) {
            sb.append(macros[i]);
            if (i < macros.length - 1)
                sb.append(", ");
        }
        sb.append("]}");
        return sb.toString();
    }
}