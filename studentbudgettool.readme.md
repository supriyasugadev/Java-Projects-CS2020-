README: Student Budget Tool
Module: Software Programming (CS2020)
Institution: University of Aberdeen
Student Name: Supriya Sugadev
Student ID: 52534540
Submission Date: 3.12.26

1. Project Overview

This project was built by using a Java Swing desktop application designed to help students track their income and spending. The tool handles everything from basic calculations to more advanced features such as Scottish Income Tax brackets, restaurant VAT, flexible time periods (weekly, monthly, annual), live spreadsheet updates, and a multi-level undo system.

2. Code Structure & Design

The code was kept clean and well-organised by seperating responsibilites into different classes:

BudgetTool: Just the starting point (main method) that kicks off the user interface safely on the Swing Event Dispatch Thread.

BudgetFrame: Handles the entire graphical interface (layout, text fields, dropdown menus, buttons) and hooks up all the event listeners so things update smoothly. 

BudgetCalculator: Keeps all the maths seperate from the UI. This is where the logic for converting different time periods into an annual baseline, as well as calculating progressive Scottish Income Tax.

BudgetState: A simple helper class that takes a snapshot of the app's current inputs and selections. This is what makes the Undo feature work without messing up references.

3. Features Implemented

Basic System

Income & Tax: Lets users enter Wages, Loans (which are correctly treated as tax-free), and Other Income. Taxable income is run through the actual Scottish Income Tax bands.

Spending & VAT: Covers food, rent, other expensives, and restaurant expenses - which automatically add 20% VAT.

Surplus/Deficit Display: Computes the net cash flow at the bottom and colour-codes it (Black for positive/zero, Red if you're in red).

Validation: If fields are left blank, they default to 0 without throwing annoying errors. Non-numeric inputs trigger a helpful error popup.

Extensions

Time Periods: Every input has a dropdown so users can choose whether an amount is per week, per month, or per year. The app normalises everything using standard conversions (like 4.3333333 weeks per month).

Live Spreadsheet Behaviour: Thanks to DocumentListener and item listeners, totals update instantly as you type or change dropdowns, so you don't even need to hit the Calculate button.

Undo Functionality

Multi-Level Undo: A Java Stack was used to save state snapshots whenever changes happened. Clicking Undo pops the late state off the stack, letting you step backward multiple times.

Testing: I included a JUnit test suite (BudgetUndoTest.java) to make sure to push and pop operations on the stack work reliably.

4. How to Run in VS Code 

1. Open up VS Code with the Java Extension Pack installed.

2. Open the folder containing BudgetTool.java and BudgetUndoTest.java.

3. Open BudgetTool.java and click Run right above the main method (or press F5).

4. To run the tests, make sure test runner is enabled in VS Code.