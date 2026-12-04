package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};

    @Test void everySequenceThroughDepthFivePreservesInvariants() {
        int checked = 0;
        int violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= 5; depth++) {
            int possibilities = 1 << (2 * depth); // 4^depth
            for (int initial : new int[] {0, 1, 3}) {
                for (int code = 0; code < possibilities; code++) {
                    GumballMachine m = new GumballMachine(initial);
                    List<String> sequence = new ArrayList<>();
                    int digits = code;
                    for (int step = 0; step < depth; step++) {
                        int event = digits & 3;
                        digits >>>= 2;
                        sequence.add(EVENTS[event]);
                        switch (event) {
                            case 0 -> m.insertCoin();
                            case 1 -> m.ejectCoin();
                            case 2 -> m.turnCrank();
                            case 3 -> m.refill(2);
                            default -> throw new AssertionError("unreachable");
                        }
                    }
                    checked++;
                    List<String> broken = new ArrayList<>();
                    if (m.getGumballs() < 0) broken.add("I1");
                    if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) broken.add("I2");
                    if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) broken.add("I3");
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial=" + initial + ", sequence=" + sequence + ", broken=" + broken;
                        }
                    }
                }
            }
        }
        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked, "All depths and initial values must be explored");
        assertEquals(0, violations, "Every explored sequence must preserve I1-I3");
    }
}
