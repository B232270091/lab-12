package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void startsIdleWithStock() {
        var machine = new GumballMachine(3);
        assertMachine(machine, IDLE, 3, 0);
        assertFalse(machine.hasCoin());
    }

    @Test
    void startsSoldOutWithoutStock() {
        var machine = new GumballMachine(0);
        assertMachine(machine, SOLD_OUT, 0, 0);
        assertFalse(machine.hasCoin());
    }

    @Test
    void idleInsertAcceptsCoinAndMovesToReady() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
        assertTrue(machine.hasCoin());
    }

    @Test
    void idleEjectDoesNothing() {
        var machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleCrankDoesNothing() {
        var machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleRefillAddsStockAndStaysIdle() {
        var machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 5, 0);
    }

    @Test
    void readyInsertRejectsExtraCoinAndStaysReady() {
        var machine = readyMachine(3);
        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
        assertTrue(machine.hasCoin());
    }

    @Test
    void readyEjectReturnsCoinAndMovesToIdle() {
        var machine = readyMachine(3);
        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
        assertFalse(machine.hasCoin());
    }

    @Test
    void readyCrankWithStockLeftMovesToIdle() {
        var machine = readyMachine(3);
        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 2, 1);
    }

    @Test
    void readyCrankWithLastGumballMovesToSoldOut() {
        var machine = readyMachine(1);
        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test
    void readyRefillAddsStockAndStaysReady() {
        var machine = readyMachine(3);
        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 5, 0);
        assertTrue(machine.hasCoin());
    }

    @Test
    void soldOutInsertRejectsCoin() {
        var machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutEjectDoesNothing() {
        var machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutCrankDoesNothing() {
        var machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefillAddsStockAndMovesToIdle() {
        var machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }

    @ParameterizedTest
    @CsvSource({
        "IDLE, 3, 0", "IDLE, 3, -1",
        "READY, 3, 0", "READY, 3, -1",
        "SOLD_OUT, 0, 0", "SOLD_OUT, 0, -1"
    })
    void nonPositiveRefillChangesNothing(State state, int stock, int amount) {
        var machine = state == READY ? readyMachine(stock) : new GumballMachine(stock);
        assertFalse(machine.refill(amount));
        assertMachine(machine, state, stock, 0);
        assertEquals(state == READY, machine.hasCoin());
    }

    @Test
    void sellingLastGumballConsumesCoin() {
        var machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
        assertFalse(machine.hasCoin(), "I3: SOLD_OUT must not hold a coin");
    }

    private static GumballMachine readyMachine(int stock) {
        var machine = new GumballMachine(stock);
        assertTrue(machine.insertCoin());
        return machine;
    }

    private static void assertMachine(GumballMachine machine, State state, int stock, int dispensed) {
        assertAll(
            () -> assertEquals(state, machine.getState(), "Төлөв"),
            () -> assertEquals(stock, machine.getGumballs(), "Үлдэгдэл"),
            () -> assertEquals(dispensed, machine.getDispensed(), "Гаргасан бохь")
        );
    }
}
