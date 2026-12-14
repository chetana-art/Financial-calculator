
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

// 1. Interface
interface Calculable {
    double calculate();
}

// 2. Custom Exception
class InvalidInputException extends Exception {
    InvalidInputException(String message) {
        super(message);
    }
}

// 3. Abstract Class
abstract class FinancialOperation implements Calculable {

    protected double principal;

    FinancialOperation(double principal) {
        this.principal = principal;
    }

    abstract void displayResult();
}

// 4. Simple Interest Class
class SimpleInterest extends FinancialOperation {

    private double rate;
    private double time;

    SimpleInterest(double p, double r, double t) {
        super(p);
        this.rate = r;
        this.time = t;
    }

    @Override
    public double calculate() {
        return (principal * rate * time) / 100;
    }

    @Override
    void displayResult() {

        double si = calculate();

        System.out.println("\n----- SIMPLE INTEREST -----");

        System.out.printf("Principal Amount : Rs. %.2f%n", principal);
        System.out.printf("Interest         : Rs. %.2f%n", si);
        System.out.printf("Total Amount     : Rs. %.2f%n",
                principal + si);
    }
}

// 5. Compound Interest Class
class CompoundInterest extends FinancialOperation {

    private double rate;
    private double time;
    private int frequency;

    CompoundInterest(double p, double r, double t, int f) {
        super(p);
        this.rate = r;
        this.time = t;
        this.frequency = f;
    }

    @Override
    public double calculate() {

        double amount = principal *
                Math.pow(1 + rate / (100 * frequency),
                        frequency * time);

        return amount - principal;
    }

    @Override
    void displayResult() {

        double ci = calculate();

        System.out.println("\n----- COMPOUND INTEREST -----");

        System.out.printf("Principal Amount : Rs. %.2f%n", principal);
        System.out.printf("Compound Interest: Rs. %.2f%n", ci);
        System.out.printf("Total Amount     : Rs. %.2f%n",
                principal + ci);
    }
}

// 6. EMI Calculator Class
class EmiCalculator extends FinancialOperation {

    protected double annualRate;
    protected int months;

    EmiCalculator(double p, double r, int m) {
        super(p);
        this.annualRate = r;
        this.months = m;
    }

    @Override
    public double calculate() {

        double monthlyRate = annualRate / (12 * 100);

        if (monthlyRate == 0) {
            return principal / months;
        }

        double factor = Math.pow(1 + monthlyRate, months);

        return (principal * monthlyRate * factor) /
                (factor - 1);
    }

    @Override
    void displayResult() {

        double emi = calculate();
        double total = emi * months;

        System.out.println("\n----- EMI CALCULATION -----");

        System.out.printf("Loan Amount    : Rs. %.2f%n", principal);
        System.out.printf("Monthly EMI    : Rs. %.2f%n", emi);
        System.out.printf("Total Payment  : Rs. %.2f%n", total);
        System.out.printf("Total Interest : Rs. %.2f%n",
                total - principal);
    }
}

// 7. Loan Analysis Class (Inheritance)
class LoanAnalysis extends EmiCalculator {

    LoanAnalysis(double p, double r, int m) {
        super(p, r, m);
    }

    @Override
    void displayResult() {

        double emi = calculate();
        double total = emi * months;
        double interest = total - principal;

        System.out.println("\n----- LOAN ANALYSIS -----");

        System.out.printf("Loan Amount    : Rs. %.2f%n", principal);
        System.out.printf("Interest Rate  : %.2f%%%n", annualRate);

        System.out.println("Duration       : " + months + " months");

        System.out.printf("Monthly EMI    : Rs. %.2f%n", emi);
        System.out.printf("Total Interest : Rs. %.2f%n", interest);
        System.out.printf("Total Repayment: Rs. %.2f%n", total);
    }
}

// 8. Main Class
public class FinancialCalculator {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<String> history = new ArrayList<>();

    // Input validation for decimal values
    static double readValue(String message, boolean allowZero)
            throws InvalidInputException {

        System.out.print(message);

        try {

            double value = Double.parseDouble(sc.nextLine());

            if (!Double.isFinite(value) ||
                    (allowZero ? value < 0 : value <= 0)) {

                throw new InvalidInputException(
                        "Please enter a valid positive value."
                );
            }

            return value;

        } catch (NumberFormatException e) {

            throw new InvalidInputException(
                    "Please enter a valid number."
            );
        }
    }

    // Input validation for integer values
    static int readInteger(String message)
            throws InvalidInputException {

        System.out.print(message);

        try {

            int value = Integer.parseInt(sc.nextLine());

            if (value <= 0) {

                throw new InvalidInputException(
                        "Value must be greater than zero."
                );
            }

            return value;

        } catch (NumberFormatException e) {

            throw new InvalidInputException(
                    "Please enter a valid integer."
            );
        }
    }

    // Method Overloading
    static void saveHistory(String record) {
        history.add(record);
    }

    static void saveHistory(String type, double result) {

        saveHistory(type + " : Rs. " +
                String.format(Locale.US, "%.2f", result));
    }

    // Display calculation history
    static void viewHistory() {

        System.out.println("\n----- CALCULATION HISTORY -----");

        if (history.isEmpty()) {

            System.out.println("No calculation history available.");

        } else {

            history.forEach(item -> System.out.println(item));
        }
    }

    // Save history to file
    static void saveToFile() {

        try {

            if (history.isEmpty()) {
                System.out.println("No history available to save.");
                return;
            }

            Files.write(
                    Path.of("FinancialHistory.txt"),
                    history,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            System.out.println(
                    "History saved successfully to FinancialHistory.txt"
            );

        } catch (IOException e) {

            System.out.println("File Error: " + e.getMessage());

        } finally {

            System.out.println("File operation completed.");
        }
    }

    // Main Method
    public static void main(String[] args) {

        int choice = 0;

        System.out.println("====================================");
        System.out.println("       FINANCIAL CALCULATOR");
        System.out.println("====================================");

        do {

            System.out.println("\n----------- MAIN MENU -----------");

            System.out.println("1. EMI Calculator");
            System.out.println("2. Simple Interest");
            System.out.println("3. Compound Interest");
            System.out.println("4. Loan Analysis");
            System.out.println("5. View History");
            System.out.println("6. Save History to File");
            System.out.println("7. Exit");

            try {

                System.out.print("\nEnter your choice: ");

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    // EMI Calculator
                    case 1: {

                        double p = readValue(
                                "Enter Loan Amount: ", false);

                        double r = readValue(
                                "Enter Annual Interest Rate (%): ", true);

                        int m = readInteger(
                                "Enter Duration in Months: ");

                        FinancialOperation obj =
                                new EmiCalculator(p, r, m);

                        obj.displayResult();

                        saveHistory("EMI", obj.calculate());

                        break;
                    }

                    // Simple Interest
                    case 2: {

                        double p = readValue(
                                "Enter Principal Amount: ", false);

                        double r = readValue(
                                "Enter Interest Rate (%): ", true);

                        double t = readValue(
                                "Enter Time in Years: ", false);

                        FinancialOperation obj =
                                new SimpleInterest(p, r, t);

                        obj.displayResult();

                        saveHistory("Simple Interest",
                                obj.calculate());

                        break;
                    }

                    // Compound Interest
                    case 3: {

                        double p = readValue(
                                "Enter Principal Amount: ", false);

                        double r = readValue(
                                "Enter Annual Interest Rate (%): ", true);

                        double t = readValue(
                                "Enter Time in Years: ", false);

                        int f = readInteger(
                                "Enter Frequency (1, 2, 4, 12): ");

                        if (f != 1 && f != 2 &&
                                f != 4 && f != 12) {

                            throw new InvalidInputException(
                                    "Frequency must be 1, 2, 4 or 12."
                            );
                        }

                        FinancialOperation obj =
                                new CompoundInterest(p, r, t, f);

                        obj.displayResult();

                        saveHistory("Compound Interest",
                                obj.calculate());

                        break;
                    }

                    // Loan Analysis
                    case 4: {

                        double p = readValue(
                                "Enter Loan Amount: ", false);

                        double r = readValue(
                                "Enter Annual Interest Rate (%): ", true);

                        int m = readInteger(
                                "Enter Loan Duration in Months: ");

                        FinancialOperation obj =
                                new LoanAnalysis(p, r, m);

                        obj.displayResult();

                        saveHistory("Loan Analysis EMI",
                                obj.calculate());

                        break;
                    }

                    // View History
                    case 5:

                        viewHistory();
                        break;

                    // Save History
                    case 6:

                        saveToFile();
                        break;

                    // Exit
                    case 7:

                        System.out.println(
                                "\nThank you for using Financial Calculator!"
                        );

                        break;

                    default:

                        System.out.println(
                                "Invalid choice! Please try again."
                        );
                }

            } catch (InvalidInputException e) {

                System.out.println("Input Error: " + e.getMessage());

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid menu choice.");

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 7);

        sc.close();
    }
}
