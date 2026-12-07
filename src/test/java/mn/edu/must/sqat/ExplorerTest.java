package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private record Event(String label, Consumer<GumballMachine> apply) {}

    private static final List<Event> EVENTS = List.of(
        new Event("insertCoin", GumballMachine::insertCoin),
        new Event("ejectCoin", GumballMachine::ejectCoin),
        new Event("turnCrank", GumballMachine::turnCrank),
        new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void invariantsHoldForEverySequenceThroughDepthFive() {
        int checked = 0;
        int violations = 0;
        String shortest = null;

        // Enumerate lengths in order. Every prefix is also checked as its own sequence.
        for (int depth = 0, combinations = 1; depth <= 5; depth++, combinations *= EVENTS.size()) {
            var sequence = new Event[depth];
            for (int initial : new int[]{0, 1, 3}) {
                for (int number = 0; number < combinations; number++) {
                    int digits = number;
                    for (int i = depth - 1; i >= 0; i--) {
                        sequence[i] = EVENTS.get(digits % EVENTS.size());
                        digits /= EVENTS.size();
                    }
                    var machine = new GumballMachine(initial);
                    for (var event : sequence) event.apply().accept(machine);
                    checked++;

                    var broken = brokenInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            String trace = Stream.of(sequence).map(Event::label)
                                .collect(Collectors.joining(" -> ", "[", "]"));
                            shortest = "initial=" + initial + ", sequence=" + trace
                                + ", invariants=" + broken + ", state=" + machine.getState()
                                + ", gumballs=" + machine.getGumballs() + ", hasCoin=" + machine.hasCoin();
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked, "The search must include every start and sequence");
        assertEquals(0, violations, shortest);
    }

    private static List<String> brokenInvariants(GumballMachine machine) {
        var broken = new ArrayList<String>(3);
        if (machine.getGumballs() < 0) broken.add("I1");
        if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) broken.add("I2");
        if (machine.hasCoin() != (machine.getState() == READY)) broken.add("I3");
        return broken;
    }
}
