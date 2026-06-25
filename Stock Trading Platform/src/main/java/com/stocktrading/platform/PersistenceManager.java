package com.stocktrading.platform;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles durable persistence of user profile, portfolio holdings, and transactions.
 * Uses BufferedReader/BufferedWriter with CSV-style records for human-readable storage.
 */
public class PersistenceManager {

    private static final String DATA_DIR = "data";
    private static final String USER_FILE = "user_profile.txt";
    private static final String PORTFOLIO_FILE = "portfolio.csv";
    private static final String TRANSACTIONS_FILE = "transactions.csv";

    private final Path dataDirectory;

    public PersistenceManager() {
        this.dataDirectory = Paths.get(DATA_DIR);
    }

    public boolean userDataExists() {
        return Files.exists(dataDirectory.resolve(USER_FILE));
    }

    /**
     * Serializes the complete user state to local text/CSV files.
     */
    public void saveUser(User user) throws IOException {
        Files.createDirectories(dataDirectory);
        writeUserProfile(user);
        writePortfolio(user);
        writeTransactions(user);
    }

    /**
     * Rehydrates user state from disk on application startup.
     */
    public User loadUser() throws IOException {
        Path userPath = dataDirectory.resolve(USER_FILE);
        if (!Files.exists(userPath)) {
            return null;
        }

        String username;
        BigDecimal cashBalance;

        try (BufferedReader reader = Files.newBufferedReader(userPath, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) {
                throw new IOException("User profile file is empty.");
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 2) {
                throw new IOException("Invalid user profile format.");
            }
            username = parts[0];
            cashBalance = new BigDecimal(parts[1]);
        }

        User user = new User(username, cashBalance);
        loadPortfolio(user);
        loadTransactions(user);
        return user;
    }

    private void writeUserProfile(User user) throws IOException {
        Path path = dataDirectory.resolve(USER_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(user.getUsername() + "," + user.getCashBalance().toPlainString());
            writer.newLine();
        }
    }

    private void writePortfolio(User user) throws IOException {
        Path path = dataDirectory.resolve(PORTFOLIO_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("symbol,quantity,averageCost");
            writer.newLine();
            for (Holding holding : user.getPortfolio().getAllHoldings()) {
                writer.write(holding.getSymbol() + ","
                        + holding.getQuantity() + ","
                        + holding.getAverageCostPerShare().toPlainString());
                writer.newLine();
            }
        }
    }

    private void writeTransactions(User user) throws IOException {
        Path path = dataDirectory.resolve(TRANSACTIONS_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("id,type,symbol,quantity,price,total,timestamp");
            writer.newLine();
            for (Transaction transaction : user.getTransactionHistory()) {
                writer.write(transaction.toCsvLine());
                writer.newLine();
            }
        }
    }

    private void loadPortfolio(User user) throws IOException {
        Path path = dataDirectory.resolve(PORTFOLIO_FILE);
        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 3) {
                    throw new IOException("Invalid portfolio line: " + line);
                }
                user.getPortfolio().restoreHolding(
                        parts[0],
                        Integer.parseInt(parts[1]),
                        new BigDecimal(parts[2]));
            }
        }
    }

    private void loadTransactions(User user) throws IOException {
        Path path = dataDirectory.resolve(TRANSACTIONS_FILE);
        if (!Files.exists(path)) {
            return;
        }

        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                transactions.add(Transaction.fromCsvLine(line));
            }
        }
        user.replaceTransactionHistory(transactions);
    }
}
