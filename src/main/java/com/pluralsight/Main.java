package com.pluralsight;

import java.sql.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Check for username/password args
        if (args.length != 2) {
            System.out.println("Application needs two arguments to run:");
            System.out.println("java com.pluralsight.Main <username> <password>");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nWhat do you want to do?");
            System.out.println("1) Display all products");
            System.out.println("2) Display all customers");
            System.out.println("3) Display all categories");   // NEW
            System.out.println("0) Exit");
            System.out.print("Select an option: ");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> displayAllProducts(username, password);
                case 2 -> displayAllCustomers(username, password);
                case 3 -> displayAllCategories(username, password);  // NEW
                case 0 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ==========================================================
    // 1) Display ALL PRODUCTS (try-with-resources)
    // ==========================================================

    private static void displayAllProducts(String username, String password) {
        String url = "jdbc:mysql://localhost:3306/northwind";

        String query = """
                SELECT ProductID, ProductName, UnitPrice, UnitsInStock
                FROM Products
                ORDER BY ProductID
                """;

        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet results = statement.executeQuery()
        ) {

            System.out.println("\n== All Products ==");

            while (results.next()) {
                System.out.println("Product ID: " + results.getInt("ProductID"));
                System.out.println("Product Name: " + results.getString("ProductName"));
                System.out.println("Unit Price: " + results.getDouble("UnitPrice"));
                System.out.println("Units In Stock: " + results.getInt("UnitsInStock"));
                System.out.println("-----------------------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // 2) Display ALL CUSTOMERS (try-with-resources)
    // ==========================================================

    private static void displayAllCustomers(String username, String password) {
        String url = "jdbc:mysql://localhost:3306/northwind";

        String query = """
                SELECT ContactName, CompanyName, City, Country, Phone
                FROM Customers
                ORDER BY Country
                """;

        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet results = statement.executeQuery()
        ) {

            System.out.println("\n== All Customers ==");

            while (results.next()) {
                System.out.println("Contact Name: " + results.getString("ContactName"));
                System.out.println("Company Name: " + results.getString("CompanyName"));
                System.out.println("City: " + results.getString("City"));
                System.out.println("Country: " + results.getString("Country"));
                System.out.println("Phone: " + results.getString("Phone"));
                System.out.println("-----------------------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // 3) Display ALL CATEGORIES (NEW)
    // ==========================================================

    private static void displayAllCategories(String username, String password) {
        String url = "jdbc:mysql://localhost:3306/northwind";

        String query = """
                SELECT CategoryID, CategoryName
                FROM Categories
                ORDER BY CategoryID
                """;

        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet results = statement.executeQuery()
        ) {

            System.out.println("\n== All Categories ==");

            while (results.next()) {
                int id = results.getInt("CategoryID");
                String name = results.getString("CategoryName");

                System.out.println(id + " - " + name);
            }

            Scanner scanner = new Scanner(System.in);
            System.out.print("\nEnter a category ID: ");
            int categoryId = scanner.nextInt();

            displayProductsByCategory(username, password, categoryId);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // 4) Display PRODUCTS filtered by CategoryID (NEW)
    // ==========================================================

    private static void displayProductsByCategory(String username, String password, int categoryId) {
        String url = "jdbc:mysql://localhost:3306/northwind";

        String query = """
                SELECT ProductID, ProductName, UnitPrice, UnitsInStock
                FROM Products
                WHERE CategoryID = ?
                ORDER BY ProductID
                """;

        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setInt(1, categoryId);

            try (ResultSet results = statement.executeQuery()) {

                System.out.println("\n== Products in Category " + categoryId + " ==");

                boolean found = false;

                while (results.next()) {
                    found = true;

                    System.out.println("Product ID: " + results.getInt("ProductID"));
                    System.out.println("Product Name: " + results.getString("ProductName"));
                    System.out.println("Unit Price: " + results.getDouble("UnitPrice"));
                    System.out.println("Units In Stock: " + results.getInt("UnitsInStock"));
                    System.out.println("---------------------------------------");
                }

                if (!found) {
                    System.out.println("No products found for that category.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
