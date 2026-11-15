import java.util.Objects;
import java.util.Stack;

public class BudgetUndoTest {

    public static class BudgetState {
        private final String[] incomeValues;
        private final int[] incomePeriods;
        private final String[] spendingValues;
        private final int[] spendingPeriods;

        public BudgetState(String[] incomeValues, int[] incomePeriods,
                          String[] spendingValues, int[] spendingPeriods) {
            this.incomeValues = incomeValues.clone();
            this.incomePeriods = incomePeriods.clone();
            this.spendingValues = spendingValues.clone();
            this.spendingPeriods = spendingPeriods.clone();
        }

        public String[] getIncomeValues() {
            return incomeValues.clone();
        }

        public int[] getIncomePeriods() {
            return incomePeriods.clone();
        }

        public String[] getSpendingValues() {
            return spendingValues.clone();
        }

        public int[] getSpendingPeriods() {
            return spendingPeriods.clone();
        }
    }

    public void testStatePushAndPop() {
        Stack<BudgetState> stack = new Stack<>();

        String[] initialIncome = {"1000", "500", "0"};
        int[] initialPeriods = {1, 1, 1};
        String[] initialSpending = {"200", "400", "50", "0"};
        int[] spendingPeriods = {1, 1, 1, 1};

        // Push initial state
        stack.push(new BudgetState(initialIncome, initialPeriods, initialSpending, spendingPeriods));
        assertEquals(1L, (long) stack.size());

        // Modify and push second state
        String[] modifiedIncome = {"2000", "500", "0"};
        stack.push(new BudgetState(modifiedIncome, initialPeriods, initialSpending, spendingPeriods));
        assertEquals(2L, (long) stack.size());

        // Perform undo (pop top)
        BudgetState poppedState = stack.pop();
        assertEquals("2000", poppedState.getIncomeValues()[0]);
        assertEquals(1, stack.size());

        // Perform second undo 
        BudgetState originalState = stack.pop();
        assertEquals("1000", originalState.getIncomeValues()[0]);
        assertTrue(stack.isEmpty());
    }

    public static void main(String[] args) {
        new BudgetUndoTest().testStatePushAndPop();
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + " but was " + actual);
        }
    }

    private static void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("Expected condition to be true");
        }
    }
}