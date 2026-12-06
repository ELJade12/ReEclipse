package jyscos;

import java.util.Scanner;

/** Student number: 21327332 */

public class Main {

    private static final int ADD = 1;
    private static final int VIEW = 2;
    private static final int EDIT = 3;
    private static final int DELETE = 4;
    private static final int EXIT = 5;

    private static void printWelcome() {
        System.out.println("=======================================");
        System.out.println("  Welcome to Jyscos Stock Control");
        System.out.println("=======================================");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println(ADD + ". Add a new product");
        System.out.println(VIEW + ". View a specific product");
        System.out.println(EDIT + ". Edit the details of a specific product");
        System.out.println(DELETE + ". Delete a specific product");
        System.out.println(EXIT + ". Exit the program");
    }

    private static int readChoice(Scanner scanner) {
        while (true) {
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from the menu.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printWelcome();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readChoice(scanner);

            switch (choice) {
                case ADD:
                    System.out.println("You selected: Add a new product.");
                    break;
                case VIEW:
                    System.out.println("You selected: View a specific product.");
                    break;
                case EDIT:
                    System.out.println("You selected: Edit a product.");
                    break;
                case DELETE:
                    System.out.println("You selected: Delete a product.");
                    break;
                case EXIT:
                    System.out.println("Goodbye, thanks for using Jyscos!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
        scanner.close();
    }
}