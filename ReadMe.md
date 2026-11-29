Module: Software Engineering (CS2020) 
Institution: University of Aberdeen
Student Name: [Supriya Sugadev]
Student ID: [52534540]
Submission Date: 03.12.26

1. 
About the Project

For this assignment, a desktop was developed for budgeting the application in Java using Swing. The tool is designed to help students track and analyse their personal finances by handling multi-category income and spending, applying accurate tax and VAT legislation, normalising various time periods, providing live spreadsheet updates, and implementing a robust multi-level Undo stack backed by Unit tests.

2. 
System Architemcture and Class Structure 

To keep the code clean, modular, and maintainable, the responsibilities were seperated across dedicated classes:

BudgetTool: The main entry point containing the main method. it ensures thread safety by launching the user interface on the Swing Event Dispatch Thread (EDT).

BudgetFrame: Extends JFrame to build the graphical user interface. It manages layout panels, input fields, dropdown menus, action buttons, and wires up live event listeners for real-time updates.

BudgetCalculator: Encapsulates all financial business logic. It handles time-period normalisation (converting weekly, monthly, and annual figures to an annual baseline) and computes progressive Scottish Income Tax across all bands.

BudgetState: An immutable snapshot class that stores deep copies of text field values and dropdown selections, protecting internal arrays from external mutation.

BudgetUndoManager: Manages a history Stack<BudgetState> to record state snapshots and handle multi-level undo rollbacks safely.

3. 
Implemented Features and Extensions

Basic System: 
- 
Multi-Category Income & Scottish Income Tax: Supports Wages, Loan (Tax-Free), and Other Income. Progressive Scottish Income Tax bands are applied to taxable income (Wages and Other Income), while Student Loans remain completely tax-free.
- 
Multi-Category Spending & Restaurant VAT: Supports Food, Rent, Restaurant Expenses, and Other Expenses. Users enter restaurant expenses before tax, and the system automatically adds 20% VAT (amount * 1.20) when calculating total spending.
- 
Surplus / Deficit Indicator: Displays net income after tax minus total spending, rendered in black when positive or zero and red when negative.
- 
Input Validation: Validates numeric entries and displays an error message for invalid inputs. Empty fields are treated as £0.00 without triggering an error.

Extensions: 
- 
Time-Period Selection & Conversion: Each income and expenditure category can be entered Per Week, Per Month, or Per Year using standard conversions (52 weeks/year, 12 months/year, 4.3333333 weeks/month).
- 
Live "Spreadsheet" Behaviour: Uses DocumentListener and ItemListener events so totals and surplus/deficit recalculate automatically whenever a value or time period changes, without requiring the user to press Calculate (though the Calculate button remains functional).

Undo & Unit Testing:
- 
Single & Multi-Level Undo: Every edit records a BudgetState snapshot onto a Stack<BudgetState>, allowing the user to step backward through single or multiple changes using the Undo button (disabled automatically when no history remains).
- 
Unit Test Suite (BudgetUndoTest.java): Verifies single-level undo, multiple consecutive LIFO undos, safe boundary handling when undoing past the start of history, a new change after an undo, and BudgetState array immutability. The tests were written in a JUnit style but run as a standalone Java program, because the JUnit library could not be set up in my VS Code environment. 

4. 
How to Compile and Run in VSCode

1. 
Open the extracted project folder in Visual Studio Code with the Extension Pack for Java installed.
2. 
Open BudgetTool.java and click "Run" above the main method (or run 'javac BudgetTool.java && java BudgetTool' in the terminal). 
3. 
To run the unit tests, open BudgetUndoTest.java and click "Run" above the main method (or run 'javac BudgetUndoTest.java && java BudgetUndoTest' in the terminal).
