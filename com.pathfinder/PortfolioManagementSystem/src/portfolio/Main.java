package portfolio;

import java.util.ArrayList;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    static ArrayList<String> names = new ArrayList<>();
    static ArrayList<Double> invested = new ArrayList<>();
    static ArrayList<Double> current = new ArrayList<>();

    static final String FILE_NAME = "investments.txt";
    static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();

        boolean running = true;
        while (running) {
            System.out.println("\n=== PORTFOLIO MANAGEMENT SYSTEM ===");
            System.out.println("1. Add Investment");
            System.out.println("2. View Investments");
            System.out.println("3. Update Investment");
            System.out.println("4. Delete Investment");
            System.out.println("5. Profit / Loss");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            switch (input.nextLine().trim()) {
                case "1": addInvestment(); break;
                case "2": viewInvestments(); break;
                case "3": updateInvestment(); break;
                case "4": deleteInvestment(); break;
                case "5": calculateProfitLoss(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option. Please try again.");
            }
        }

        System.out.println("Goodbye!");
    }

    public static void addInvestment() {
        System.out.print("Enter investment name: ");
        String name = input.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Investment name cannot be empty.");
            return;
        }

        Double amount = readNonNegativeAmount("Enter invested amount: ");
        if (amount == null) return;

        Double value = readNonNegativeAmount("Enter current value: ");
        if (value == null) return;

        names.add(name.replace("|", " "));
        invested.add(amount);
        current.add(value);

        saveData();
        System.out.println("Investment added successfully!");
    }

    public static void viewInvestments() {
        if (names.isEmpty()) {
            System.out.println("No investments found.");
            return;
        }

        System.out.printf("%-5s %-25s %18s %18s%n",
                "ID", "Investment Name", "Invested Amount", "Current Value");
        System.out.println("--------------------------------------------------------------------------");

        for (int i = 0; i < names.size(); i++) {
            System.out.printf("%-5d %-25s %18.2f %18.2f%n",
                    i + 1, names.get(i), invested.get(i), current.get(i));
        }
    }

    public static void updateInvestment() {
        viewInvestments();
        if (names.isEmpty()) return;

        int index = readInvestmentIndex("Enter the ID to update: ");
        if (index == -1) return;

        System.out.print("Enter new name (press Enter to keep \""
                + names.get(index) + "\"): ");
        String name = input.nextLine().trim();

        if (!name.isEmpty()) {
            names.set(index, name.replace("|", " "));
        }

        Double amount = readNonNegativeAmount(
                "Enter new invested amount (press Enter to keep "
                        + invested.get(index) + "): ",
                invested.get(index));
        if (amount == null) return;

        Double value = readNonNegativeAmount(
                "Enter new current value (press Enter to keep "
                        + current.get(index) + "): ",
                current.get(index));
        if (value == null) return;

        invested.set(index, amount);
        current.set(index, value);

        saveData();
        System.out.println("Investment updated successfully!");
    }

    public static void deleteInvestment() {
        viewInvestments();
        if (names.isEmpty()) return;

        int index = readInvestmentIndex("Enter the ID to delete: ");
        if (index == -1) return;

        System.out.print("Delete \"" + names.get(index) + "\"? (y/n): ");
        if (input.nextLine().trim().equalsIgnoreCase("y")) {
            names.remove(index);
            invested.remove(index);
            current.remove(index);

            saveData();
            System.out.println("Investment deleted successfully!");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    public static void calculateProfitLoss() {
        double totalInvested = 0;
        double totalCurrent = 0;

        for (int i = 0; i < names.size(); i++) {
            totalInvested += invested.get(i);
            totalCurrent += current.get(i);
        }

        double result = totalCurrent - totalInvested;

        System.out.printf("Total Investment: %.2f%n", totalInvested);
        System.out.printf("Current Value: %.2f%n", totalCurrent);

        if (result > 0) {
            System.out.printf("Total Profit: %.2f%n", result);
        } else if (result < 0) {
            System.out.printf("Total Loss: %.2f%n", Math.abs(result));
        } else {
            System.out.println("No Profit, No Loss.");
        }
    }

    private static int readInvestmentIndex(String prompt) {
        System.out.print(prompt);

        try {
            int id = Integer.parseInt(input.nextLine().trim());

            if (id < 1 || id > names.size()) {
                System.out.println("Invalid investment ID.");
                return -1;
            }

            return id - 1;
        } catch (NumberFormatException ex) {
            System.out.println("Please enter a valid whole number.");
            return -1;
        }
    }

    private static Double readNonNegativeAmount(String prompt) {
        return readNonNegativeAmount(prompt, null);
    }

    private static Double readNonNegativeAmount(
            String prompt, Double defaultValue) {
        System.out.print(prompt);
        String text = input.nextLine().trim();

        if (text.isEmpty() && defaultValue != null) {
            return defaultValue;
        }

        try {
            double amount = Double.parseDouble(text);

            if (amount < 0) {
                System.out.println("Amounts cannot be negative.");
                return null;
            }

            return amount;
        } catch (NumberFormatException ex) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }

    public static void saveData() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(FILE_NAME), StandardCharsets.UTF_8)) {

            for (int i = 0; i < names.size(); i++) {
                writer.write(names.get(i) + "|"
                        + invested.get(i) + "|"
                        + current.get(i));
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Error saving investment data!");
        }
    }

    public static void loadData() {
        Path path = Paths.get(FILE_NAME);

        if (!Files.exists(path)) return;

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                if (parts.length == 3) {
                    try {
                        names.add(parts[0]);
                        invested.add(Double.parseDouble(parts[1]));
                        current.add(Double.parseDouble(parts[2]));
                    } catch (NumberFormatException ex) {
                        // Skip invalid records.
                    }
                }
            }
        } catch (IOException ex) {
            System.out.println("Error loading investment data!");
        }
    }
}