import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.util.Stack;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * BudgetTool - A comprehensive budgeting application built in Java Swing.
 * Implements Basic income/spending calculation, Scottish Income Tax, Restaurant VAT,
 * time-period conversions, live spreadsheet updates, and multi-level Undo.
 */
public class BudgetTool {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BudgetTool().showFrame();
        });
    }

    private void showFrame() {
        BudgetFrame frame = new BudgetFrame();
        frame.setVisible(true);
    }
}

/**
 * Represents an immutable snapshot of the application for the Undo stack.
 */
class BudgetState {
    private final String[] incomeValues;
    private final int[] incomePeriods;
    private final String[] spendingValues;
    private final int[] spendingPeriods;

    public BudgetState(String[] incomeValues, int[] incomePeriods, String[] spendingValues, int[] spendingPeriods) {
        this.incomeValues = incomeValues.clone();
        this.incomePeriods = incomePeriods.clone();
        this.spendingValues = spendingValues.clone();
        this.spendingPeriods = spendingPeriods.clone();
    }

    public String[] getIncomeValues() { return incomeValues.clone(); }
    public int[] getIncomePeriods() { return incomePeriods.clone(); }
    public String[] getSpendingValues() { return spendingValues.clone(); }
    public int[] getSpendingPeriods() { return spendingPeriods.clone(); }

}

/**
 * Encapsulates financial calculations logic including Scottish Income Tax and VAT.
 */
class BudgetCalculator {
    public static double convertToAnnual(double amount, int periodIndex) {
        return switch (periodIndex) {
            case 0 -> amount * 52; // Per Week
            case 1 -> amount * 12; // Per Month
            default -> amount; // Per Year
        };
    }
    public static double convertFromAnnual(double amount, int periodIndex) {
        return switch (periodIndex) {
            case 0 -> amount / 12 / 4.3333333; // Per Week
            case 1 -> amount / 12; // Per Month
            default -> amount; // Per Year
        };
    }

    /**
     * Computes progressive Scottish Income tax on annual taxable income.
     * Tax bands for 2026/27:
     * - Up to £12570; 0% (Personal Allowance)
     * - £12571 to £16537: 19%
     * - £16538 to £29526: 20%
     * - £29527 to £43662: 21%
     * - £43663 to £75000: 42%
     * - £75001 to £125140: 48%
     */
    public static double calculateScottishTax(double annualTaxableIncome) {
        if (annualTaxableIncome <= 12570) return 0.0;
        double tax = 0.0;

        if (annualTaxableIncome > 12570) {
            double taxable = Math.min(annualTaxableIncome, 16537) - 12570;
            if (taxable > 0) tax += taxable * 0.19;
        }
        if (annualTaxableIncome > 16537) {
            double taxable = Math.min(annualTaxableIncome, 29526) - 16537;
            if (taxable > 0) tax += taxable * 0.20;
        }
        if (annualTaxableIncome > 29526) {
            double taxable = Math.min(annualTaxableIncome, 43662) - 29526;
            if (taxable > 0) tax += taxable * 0.21;
        }
        if (annualTaxableIncome > 43662) {
            double taxable = Math.min(annualTaxableIncome, 75000) - 43662;
            if (taxable > 0) tax += taxable * 0.42;
        }
        if (annualTaxableIncome > 75000) {
            double taxable = Math.min(annualTaxableIncome, 125140) - 75000;
            if (taxable > 0) tax += taxable * 0.45;
        }

        if (annualTaxableIncome > 125140) {
            double taxable = annualTaxableIncome - 125140;
            if (taxable > 0) tax += taxable * 0.48;
        }
        return tax;
    }

    public static double addRestaurantVAT(double amount) {
        return amount * 1.20;
    }
}

/**
 * Main Graphical User Interface for the Student Budget Tool.
 */
class BudgetFrame extends JFrame {
    private JTextField[] incomeFields;
    private JComboBox<String>[] incomePeriodCombos;
    private final String[] spendingLabels = {"Food", "Rent", "Restaurant Expenses (+20% VAT)", "Other Expenses"};
    private JTextField[] spendingFields;
    private JComboBox<String>[] spendingPeriodCombos;

    private JLabel grossIncomeLabel;
    private JLabel totalIncomeLabel;
    private JLabel totalSpendingLabel;
    private JLabel surplusDeficitLabel;
        private JComboBox<String> resultsPeriodCombo;
    private JButton undoButton;
    private JButton calculateButton;

    private final Stack<BudgetState> undoStack = new Stack<>();
    private boolean isRestoringState = false;

    private final String[] incomeLabels = {"Wages", "Loan (Tax-Free)", "Other Income"};
    private final String[] periods = {"Per Week", "Per Month", "Per Year"};

    public BudgetFrame() {
        setTitle("Student Budget Tool - Aberdeen");
        setSize(750, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        saveState();
        updateCalculations();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel incomePanel = new JPanel(new GridLayout(incomeLabels.length + 1, 3, 10, 8));
        incomePanel.setBorder(BorderFactory.createTitledBorder("Income Sources"));
        incomePanel.add(new JLabel("Category"));
        incomePanel.add(new JLabel("Amount (£)"));
        incomePanel.add(new JLabel("Time Period"));

        incomeFields = new JTextField[incomeLabels.length];
        incomePeriodCombos = new JComboBox[incomeLabels.length];

        for (int numIncome = 0; numIncome < incomeLabels.length; numIncome++) {
            incomePanel.add(new JLabel(incomeLabels[numIncome]));
            incomeFields[numIncome] = new JTextField("0.00", 10);
            incomePeriodCombos[numIncome] = new JComboBox<>(periods);
            incomePeriodCombos[numIncome].setSelectedIndex(1);

            incomePanel.add(incomeFields[numIncome]);
            incomePanel.add(incomePeriodCombos[numIncome]);

            incomeFields[numIncome].getDocument().addDocumentListener(new SimpleDocumentListener(this::handleFieldChange));
            incomePeriodCombos[numIncome].addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    handleFieldChange();
                }
            });
        }
        mainPanel.add(incomePanel);
        mainPanel.add(Box.createVerticalStrut(10));

        JPanel spendingPanel = new JPanel(new GridLayout(spendingLabels.length + 1, 3, 10, 8));
        spendingPanel.setBorder(BorderFactory.createTitledBorder("Expenditure / Spending"));
        spendingPanel.add(new JLabel("Category"));
        spendingPanel.add(new JLabel("Amount (£)"));
        spendingPanel.add(new JLabel("Time Period"));

        spendingFields = new JTextField[spendingLabels.length];
        spendingPeriodCombos = new JComboBox[spendingLabels.length];

        for (int numExpense = 0; numExpense < spendingLabels.length; numExpense++) {
            spendingPanel.add(new JLabel(spendingLabels[numExpense]));
            spendingFields[numExpense] = new JTextField("0.00", 10);
            spendingPeriodCombos[numExpense] = new JComboBox<>(periods);
            spendingPeriodCombos[numExpense].setSelectedIndex(1);

            spendingPanel.add(spendingFields[numExpense]);
            spendingPanel.add(spendingPeriodCombos[numExpense]);

            spendingFields[numExpense].getDocument().addDocumentListener(new SimpleDocumentListener(this::handleFieldChange));
            spendingPeriodCombos[numExpense].addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    handleFieldChange();
                }
            });
        }
        mainPanel.add(spendingPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        JPanel summaryPanel = new JPanel(new GridLayout(5, 2, 10, 8));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Financial Summary (Annualised)"));
                summaryPanel.add(new JLabel("Show Results:"));
        resultsPeriodCombo = new JComboBox<>(periods);
        resultsPeriodCombo.setSelectedIndex(2);
        resultsPeriodCombo.addItemListener(e -> updateCalculations());
        summaryPanel.add(resultsPeriodCombo);

        summaryPanel.add(new JLabel("Gross Income:"));
        grossIncomeLabel = new JLabel("£0.00");
        summaryPanel.add(grossIncomeLabel);

        summaryPanel.add(new JLabel("Total Income (After Scottish Tax):"));
        totalIncomeLabel = new JLabel("£0.00");
        summaryPanel.add(totalIncomeLabel);

        summaryPanel.add(new JLabel("Total Spending:"));
        totalSpendingLabel = new JLabel("£0.00");
        summaryPanel.add(totalSpendingLabel);

        summaryPanel.add(new JLabel("Net Surplus / Deficit:"));
        surplusDeficitLabel = new JLabel("£0.00");
        surplusDeficitLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(surplusDeficitLabel);

        mainPanel.add(summaryPanel);
        add(mainPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        calculateButton = new JButton("Calculate");
        undoButton = new JButton("Undo");
        JButton resetButton = new JButton("Reset");

        undoButton.setEnabled(false);

        calculateButton.addActionListener(e -> updateCalculations());
        undoButton.addActionListener(e -> performUndo());
        resetButton.addActionListener(e -> resetForm());

        controlPanel.add(undoButton);
        controlPanel.add(resetButton);
        controlPanel.add(calculateButton);
        add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Captures current state onto the stack before changes occur.
     */
    private void saveState() {
        if (isRestoringState) return;

        String[] incVals = new String[incomeFields.length];
        int[] incPers = new int[incomeFields.length];
        for (int numIncome = 0; numIncome < incomeFields.length; numIncome++) {
            incVals[numIncome] = incomeFields[numIncome].getText();
            incPers[numIncome] = incomePeriodCombos[numIncome].getSelectedIndex();
        }

        String[] speVals = new String[spendingFields.length];
        int[] spePers = new int[spendingFields.length];
        for (int numExpense = 0; numExpense < spendingFields.length; numExpense++) {
            speVals[numExpense] = spendingFields[numExpense].getText();
            spePers[numExpense] = spendingPeriodCombos[numExpense].getSelectedIndex();
        }

        undoStack.push(new BudgetState(incVals, incPers, speVals, spePers));
        undoButton.setEnabled(undoStack.size() > 1);
    }

    private void handleFieldChange() {
        if (!isRestoringState) {
            saveState();
        }
        updateCalculations();
    }

    /**
     * Performs multi-level undo by popping the stack.
     */
    private void performUndo() {
        if (undoStack.size() <2 ) return;

                isRestoringState = true;
        undoStack.pop();
      BudgetState previousState = undoStack.peek();

        String[] incVals = previousState.getIncomeValues();
        int[] incPers = previousState.getIncomePeriods();
        for (int numIncome = 0; numIncome < incomeFields.length; numIncome++) {
            incomeFields[numIncome].setText(incVals[numIncome]);
            incomePeriodCombos[numIncome].setSelectedIndex(incPers[numIncome]);
        }

        String[] speVals = previousState.getSpendingValues();
        int[] spePers = previousState.getSpendingPeriods();
        for (int numExpense = 0; numExpense < spendingFields.length; numExpense++) {
            spendingFields[numExpense].setText(speVals[numExpense]);
            spendingPeriodCombos[numExpense].setSelectedIndex(spePers[numExpense]);
        }

        isRestoringState = false;
        undoButton.setEnabled(undoStack.size() > 1);
        updateCalculations();
    }

    /**
     * Core calculations logic parsing inputs, applying tax and VAT, and checking bounds.
     */
    private void updateCalculations() {
        try {
            double totalTaxableIncomeAnnual = 0.0;
            double totalTaxFreeIncomeAnnual = 0.0;

            for (int numIncome = 0; numIncome < incomeFields.length; numIncome++) {
                double val = parseInput(incomeFields[numIncome].getText());
                double annualVal = BudgetCalculator.convertToAnnual(val, incomePeriodCombos[numIncome].getSelectedIndex());

                if (numIncome == 1) {
                    totalTaxFreeIncomeAnnual += annualVal;
                } else {
                    totalTaxableIncomeAnnual += annualVal;
                }
            }

            double annualTaxPaid = BudgetCalculator.calculateScottishTax(totalTaxableIncomeAnnual);
            double netTaxableIncomeAnnual = totalTaxableIncomeAnnual - annualTaxPaid;
            double totalNetIncomeAnnual = netTaxableIncomeAnnual + totalTaxFreeIncomeAnnual;

            double totalSpendingAnnual = 0.0;
            for (int numExpense = 0; numExpense < spendingFields.length; numExpense ++) {
                double val = parseInput(spendingFields[numExpense].getText());
                double annualVal = BudgetCalculator.convertToAnnual(val, spendingPeriodCombos[numExpense].getSelectedIndex());
                if (numExpense == 2) {
                    annualVal = BudgetCalculator.addRestaurantVAT(annualVal);
                }

                totalSpendingAnnual += annualVal;
            }

            double surplusDeficit = totalNetIncomeAnnual - totalSpendingAnnual;
            int resultsPeriod = resultsPeriodCombo.getSelectedIndex();

            grossIncomeLabel.setText(String.format("£%.2f", BudgetCalculator.convertFromAnnual(totalTaxableIncomeAnnual + totalTaxFreeIncomeAnnual, resultsPeriod)));
            totalIncomeLabel.setText(String.format("£%.2f", BudgetCalculator.convertFromAnnual(totalNetIncomeAnnual, resultsPeriod)));
            totalSpendingLabel.setText(String.format("£%.2f", BudgetCalculator.convertFromAnnual(totalSpendingAnnual, resultsPeriod)));
            surplusDeficitLabel.setText(String.format("£%.2f", BudgetCalculator.convertFromAnnual(surplusDeficit, resultsPeriod)));

            if (surplusDeficit < 0) {
                surplusDeficitLabel.setForeground(Color.RED);
            } else {
                surplusDeficitLabel.setForeground(Color.BLACK);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values in all fields.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Parses text field input. Empty fields are treated as 0.0 as required.
     */
    private double parseInput(String text) throws NumberFormatException {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }
    double value = Double.parseDouble(text.trim());
        if (value < 0) {
            throw new NumberFormatException("Negative amounts are not allowed.");
        }
        return value;
    }

    private void resetForm() {
        if (incomeFields == null || spendingFields == null) return;

        saveState();
        isRestoringState = true;
        for (JTextField tf : incomeFields) tf.setText("0.00");
        for (JTextField tf : spendingFields) tf.setText("0.00");
        for (JComboBox<String> combo : incomePeriodCombos) combo.setSelectedIndex(1);
        for (JComboBox<String> combo : spendingPeriodCombos) combo.setSelectedIndex(1);
        isRestoringState = false;
        updateCalculations();
    }

    interface DocumentAction {
        void onChange();
    }

    class SimpleDocumentListener implements DocumentListener {
        private final DocumentAction action;

        public SimpleDocumentListener(DocumentAction action) {
            this.action = action;
        }

        @Override
        public void insertUpdate(DocumentEvent e) { action.onChange(); }
        @Override
        public void removeUpdate(DocumentEvent e) { action.onChange(); }
        @Override
        public void changedUpdate(DocumentEvent e) { action.onChange(); }
    }
}
