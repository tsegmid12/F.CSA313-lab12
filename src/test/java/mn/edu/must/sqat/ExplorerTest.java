package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private static final int MAX_DEPTH = 5;
    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    private static final Event[] EVENTS = Event.values();

    @Test
    void allSequencesThroughDepthFivePreserveInvariants() {
        SearchResult result = new SearchResult();

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int initialGumballs : INITIAL_GUMBALLS) {
                explore(initialGumballs, new Event[depth], 0, result);
            }
        }

        String report = formatReport(result);
        System.out.print(report);
        assertEquals(0, result.violations.size(),
                "Invariant violations found; see bounded-checker report above.");
    }

    private static void explore(int initialGumballs, Event[] sequence, int index,
                                SearchResult result) {
        if (index == sequence.length) {
            checkSequence(initialGumballs, sequence, result);
            return;
        }

        for (Event event : EVENTS) {
            sequence[index] = event;
            explore(initialGumballs, sequence, index + 1, result);
        }
    }

    private static void checkSequence(int initialGumballs, Event[] sequence,
                                      SearchResult result) {
        GumballMachine machine = new GumballMachine(initialGumballs);
        for (Event event : sequence) {
            event.apply(machine);
        }
        result.checkedExecutions++;

        List<String> failedInvariants = failedInvariants(machine);
        if (!failedInvariants.isEmpty()) {
            List<String> events = Arrays.stream(sequence)
                    .map(Event::label)
                    .collect(Collectors.toList());
            Violation violation = new Violation(initialGumballs, events, failedInvariants);
            result.violations.add(violation);
            if (result.shortestCounterexample == null) {
                result.shortestCounterexample = violation;
            }
        }
    }

    private static List<String> failedInvariants(GumballMachine machine) {
        List<String> failures = new ArrayList<>();
        if (machine.getGumballs() < 0) {
            failures.add("I1");
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT)
                != (machine.getGumballs() == 0)) {
            failures.add("I2");
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            failures.add("I3");
        }
        return failures;
    }

    private static String formatReport(SearchResult result) {
        StringBuilder report = new StringBuilder()
                .append("Bounded checker: depths 0..").append(MAX_DEPTH).append('\n')
                .append("Starting gumballs: ").append(Arrays.toString(INITIAL_GUMBALLS)).append('\n')
                .append("Events: [insertCoin, ejectCoin, turnCrank, refill(2)]\n")
                .append("Checked executions: ").append(result.checkedExecutions).append('\n')
                .append("Invariant-violating executions: ").append(result.violations.size()).append('\n');

        if (result.shortestCounterexample != null) {
            report.append("Shortest counterexample: ")
                    .append(result.shortestCounterexample).append('\n');
        } else {
            report.append("Shortest counterexample: none\n");
        }

        report.append("Violations:\n");
        for (Violation violation : result.violations) {
            report.append("  ").append(violation).append('\n');
        }
        return report.toString();
    }

    private enum Event {
        INSERT_COIN("insertCoin", GumballMachine::insertCoin),
        EJECT_COIN("ejectCoin", GumballMachine::ejectCoin),
        TURN_CRANK("turnCrank", GumballMachine::turnCrank),
        REFILL_TWO("refill(2)", machine -> machine.refill(2));

        private final String label;
        private final MachineAction action;

        Event(String label, MachineAction action) {
            this.label = label;
            this.action = action;
        }

        private String label() {
            return label;
        }

        private void apply(GumballMachine machine) {
            action.apply(machine);
        }
    }

    @FunctionalInterface
    private interface MachineAction {
        boolean apply(GumballMachine machine);
    }

    private static final class SearchResult {
        private int checkedExecutions;
        private final List<Violation> violations = new ArrayList<>();
        private Violation shortestCounterexample;
    }

    private record Violation(int initialGumballs, List<String> events,
                             List<String> invariants) {
    }
}
