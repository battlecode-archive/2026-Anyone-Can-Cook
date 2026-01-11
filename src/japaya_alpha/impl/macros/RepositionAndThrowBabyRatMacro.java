package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.util.SymmetryManager;

public class RepositionAndThrowBabyRatMacro extends Macro{

    public RepositionAndThrowBabyRatMacro(){
        super("movement", "action");
    }

    @Override
    public void runImpl() throws GameActionException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'runImpl'");
    }

    @Override
    public void updateCost() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateCost'");
    }

    @Override
    public void updateRisk() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateRisk'");
    }
    
    @Override
    public String toString() {
        return "Macro{" + "RepositionAndThrowBabyRatMacro" + 
                "cost=" + cost.values[0] + cost.values[1] +
                ", risk=" + risk.values[0] + risk.values[1] +
                ", tags=" + tags +
                '}';
    }
}
