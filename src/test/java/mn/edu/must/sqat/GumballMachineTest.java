package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void initialPositiveStockStartsIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void initialZeroStockStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleInsertCoinTransitionsToReady() {
        GumballMachine machine = new GumballMachine(2);

        assertTrue(machine.insertCoin());

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(2);

        assertFalse(machine.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(2);

        assertFalse(machine.turnCrank());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleRefillAddsGumballs() {
        GumballMachine machine = new GumballMachine(2);

        assertTrue(machine.refill(3));

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyInsertCoinIsIgnoredAndRetainsFirstCoin() {
        GumballMachine machine = machineWithCoin(2);

        assertFalse(machine.insertCoin());

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyEjectCoinReturnsToIdle() {
        GumballMachine machine = machineWithCoin(2);

        assertTrue(machine.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyTurnCrankWithMultipleGumballsReturnsToIdle() {
        GumballMachine machine = machineWithCoin(3);

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyTurnCrankWithLastGumballSellsOut() {
        GumballMachine machine = machineWithCoin(1);

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyRefillAddsGumballsAndRemainsReady() {
        GumballMachine machine = machineWithCoin(2);

        assertTrue(machine.refill(2));

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(4, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutInsertCoinIsRejected() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutRefillTransitionsToIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void nonPositiveRefillIsIgnoredInEveryState() {
        GumballMachine[] machines = {
                new GumballMachine(2),
                machineWithCoin(2),
                new GumballMachine(0)
        };

        for (GumballMachine machine : machines) {
            GumballMachine.State stateBefore = machine.getState();
            boolean coinBefore = machine.hasCoin();
            int gumballsBefore = machine.getGumballs();
            int dispensedBefore = machine.getDispensed();

            assertFalse(machine.refill(0));
            assertFalse(machine.refill(-1));

            assertEquals(stateBefore, machine.getState());
            assertEquals(coinBefore, machine.hasCoin());
            assertEquals(gumballsBefore, machine.getGumballs());
            assertEquals(dispensedBefore, machine.getDispensed());
        }
    }

    @Test
    void regressionLastGumballClearsCoinFlag() {
        GumballMachine machine = machineWithCoin(1);

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    private static GumballMachine machineWithCoin(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        return machine;
    }
}
