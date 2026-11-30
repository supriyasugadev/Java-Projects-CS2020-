import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BudgetUndoTest {

    private BudgetUndoManager undoManager;
    private BudgetState initialState;
    private BudgetState firstChangeState;
    private BudgetState secondChangeState;

    @BeforeEach
    public void setUpTestEnvironment() {
        undoManager = new BudgetUndoManager();

        initialState = new BudgetState(
            new String[]{"500.00", "300.00", "50.00"},
            new int[]{0, 1, 2},
            new String[]{"100.00", "400.00", "25.00", "10.00"},
            new int[]{0, 1, 2, 0}
        );

        firstChangeState = new BudgetState(
            new String[]{"1200.00", "500.00", "100.00"},
            new int[]{1, 1, 1},
            new String[]{"180.00", "450.00", "40.00", "20.00"},
            new int[]{1, 1, 1, 1}
        );

        secondChangeState = new BudgetState(
            new String[]{"2200.00", "500.00", "250.00"},
            new int[]{1, 1, 1},
            new String[]{"220.00", "450.00", "75.00", "50.00"},
            new int[]{1, 1, 1, 1}
        );
    }

    @Test
    public void testSingleLevelUndo() {
        undoManager.recordState(initialState);
        assertFalse(undoManager.canUndo(), "Undo should not be available with only the initial state.");
        assertEquals(1, undoManager.getHistorySize(), "History stack size should be 1.");

        undoManager.recordState(firstChangeState);
        assertEquals(2, undoManager.getHistorySize(), "History stack size should be 2.");

        BudgetState restoredState = undoManager.undoLastChange();
        assertNotNull(restoredState, "Restored state should not be null.");
        assertEquals("500.00", restoredState.getSavedIncomeAmounts()[0], "Wages should revert to initial 500.00");
        assertEquals("300.00", restoredState.getSavedIncomeAmounts()[1], "Loan should revert to initial 300.00");
        assertEquals(0, restoredState.getSavedIncomePeriods()[0], "Income period should revert to its initial value.");
        assertEquals("100.00", restoredState.getSavedSpendingAmounts()[0], "Food spending should revert to initial 100.00");

    }

    @Test
    public void testMultipleConsecutiveUndos() {
        undoManager.recordState(initialState);
        undoManager.recordState(firstChangeState);
        undoManager.recordState(secondChangeState);
        assertEquals(3, undoManager.getHistorySize(), "History stack size should be 3.");

        BudgetState firstPop = undoManager.undoLastChange();
        assertNotNull(firstPop);
        assertEquals("1200.00", firstPop.getSavedIncomeAmounts()[0], "First undo should restore wages to 1200.00.");
        assertEquals("180.00", firstPop.getSavedSpendingAmounts()[0], "First undo should restore food to 180.00.");

        BudgetState secondPop = undoManager.undoLastChange();
        assertNotNull(secondPop);
        assertEquals("500.00", secondPop.getSavedIncomeAmounts()[0], "Second undo should restore wages to initial 500.00");
        assertEquals("100.00", secondPop.getSavedSpendingAmounts()[0], "Second undo should restore food to initial 100.00.");

    }

    @Test
    public void testUndoThreeTimesWithOnlyTwoChanges() {
        undoManager.recordState(initialState);
        undoManager.recordState(firstChangeState);
        assertEquals(2, undoManager.getHistorySize(), "Stack should contain exactly 2 recorded states.");

        BudgetState undoOneResult = undoManager.undoLastChange();
        assertNotNull(undoOneResult);
        assertEquals("500.00", undoOneResult.getSavedIncomeAmounts()[0], "First undo should restore the initial state.");

        assertNull(undoManager.undoLastChange(), "Second undo should return null once no prior state remains.");
        assertNull(undoManager.undoLastChange(), "Third undo should return null when no history remains.");
        assertFalse(undoManager.canUndo(), "canUndo() should return false after stack is exhausted.");

    }

    @Test
    public void testStateImmutability() {
        String[] externalIncomeArray = {"999.00", "444.00", "11.00"};
        int[] externalIncomePeriods = {1, 2, 0};
        String[] externalSpendingArray = {"50.00", "500.00", "15.00", "5.00"};
        int[] externalSpendingPeriods = {1, 0, 2, 1};

        BudgetState snapshot = new BudgetState(
            externalIncomeArray, externalIncomePeriods,
            externalSpendingArray, externalSpendingPeriods
        );

        externalIncomeArray[0] = "MUTATION_TEST";
        externalSpendingPeriods[0] = 9;

        assertEquals("999.00", snapshot.getSavedIncomeAmounts()[0],
            "BudgetState must clone arrays to prevent external mutation.");
        assertEquals(1, snapshot.getSavedSpendingPeriods()[0],
            "BudgetState must clone spending periods to prevent external mutation.");
    }

    @Test
    public void testNewChangeAfterUndo() {
        undoManager.recordState(initialState);
        undoManager.recordState(firstChangeState);
        undoManager.undoLastChange();

        undoManager.recordState(secondChangeState);
        assertEquals(2, undoManager.getHistorySize(), "History should hold the initial state and the new change.");
        assertTrue(undoManager.canUndo(), "Undo should be available after a new change.");

        BudgetState restoredState = undoManager.undoLastChange();
        assertEquals("500.00", restoredState.getSavedIncomeAmounts()[0], "Undo should go back to the initial state, not the undone change.");

    }

    /** Immutable snapshot of income and spending data. */
    private static final class BudgetState {
        private final String[] incomeAmounts;
        private final int[] incomePeriods;
        private final String[] spendingAmounts;
        private final int[] spendingPeriods;

        BudgetState(String[] incomeAmounts, int[] incomePeriods,
                    String[] spendingAmounts, int[] spendingPeriods) {
            this.incomeAmounts = incomeAmounts.clone();
            this.incomePeriods = incomePeriods.clone();
            this.spendingAmounts = spendingAmounts.clone();
            this.spendingPeriods = spendingPeriods.clone();
        }

        String[] getSavedIncomeAmounts() { return incomeAmounts.clone(); }
        int[] getSavedIncomePeriods() { return incomePeriods.clone(); }
        String[] getSavedSpendingAmounts() { return spendingAmounts.clone(); }
        int[] getSavedSpendingPeriods() { return spendingPeriods.clone(); }
    }

    /** Bounded by recorded history; undo returns the previous snapshot. */
    private static final class BudgetUndoManager {
        private final java.util.List<BudgetState> history = new java.util.ArrayList<>();

        void recordState(BudgetState state) {
            if (state == null) throw new IllegalArgumentException("State must not be null.");
            history.add(state);
        }

        BudgetState undoLastChange() {
            if (history.size() < 2) return null;
            history.remove(history.size() - 1);
            return history.get(history.size() - 1);
        }

        boolean canUndo() { return history.size() > 1; }
        int getHistorySize() { return history.size(); }
    }
}
