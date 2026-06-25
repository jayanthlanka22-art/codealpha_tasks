package com.stocktrading.platform;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Scanner;

/**
 * Application entry point with an interactive console menu.
 * Wires together domain services: Market, TradingEngine, and PersistenceManager.
 */
public class Main {

    /** Starting balance for new accounts: ₹5,00,000 (five lakh rupees). */
    private static final BigDecimal DEFAULT_STARTING_CASH = new BigDecimal("500000.00");

    private final Scanner scanner;
    private final Market market;
    private final TradingEngine tradingEngine;
    private final PersistenceManager persistenceManager;
    private User user;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.market = new Market();
        this.tradingEngine = new TradingEngine(market);
        this.persistenceManager = new PersistenceManager();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        printBanner();
        initializeUser();
        boolean running = true;

        while (running) {
            try {
                printMenu();
                int choice = ConsoleInput.readMenuChoice(scanner, "Enter your choice: ", 1, 8);

                switch (choice) {
                    case 1 -> displayMarket();
                    case 2 -> handleBuy();
                    case 3 -> handleSell();
                    case 4 -> displayPortfolio();
                    case 5 -> displayTransactionHistory();
                    case 6 -> refreshMarketPrices();
                    case 7 -> {
                        saveAndExit();
                        running = false;
                    }
                    case 8 -> {
                        System.out.println("Exiting without saving. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Unexpected option. Please try again.");
                }
            } catch (Exception ex) {
                System.out.println("An unexpected error occurred: " + ex.getMessage());
                System.out.println("The application will continue. Please try again.");
            }
        }
        scanner.close();
    }

    private void initializeUser() {
        try {
            if (persistenceManager.userDataExists()) {
                user = persistenceManager.loadUser();
                System.out.println("Welcome back, " + user.getUsername() + "!");
                System.out.println("Your portfolio and transaction history were restored from disk.");
            } else {
                createNewUser();
            }
        } catch (IOException ex) {
            System.out.println("Could not load saved data: " + ex.getMessage());
            System.out.println("Starting with a fresh account.");
            createNewUser();
        }
        System.out.printf("Available cash balance: %s%n%n",
                CurrencyFormatter.format(user.getCashBalance()));
    }

    private void createNewUser() {
        String username = ConsoleInput.readNonEmptyString(scanner, "Enter your username: ");
        user = new User(username, DEFAULT_STARTING_CASH);
        System.out.printf("Account created for %s with %s starting cash (INR).%n",
                username, CurrencyFormatter.format(DEFAULT_STARTING_CASH));
    }

    private void printBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     INDIAN STOCK TRADING PLATFORM — NSE/BSE Console        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printMenu() {
        System.out.println();
        System.out.println("──────────── Main Menu ────────────");
        System.out.println(" 1. View Market Data");
        System.out.println(" 2. Buy Shares");
        System.out.println(" 3. Sell Shares");
        System.out.println(" 4. View Portfolio & Performance");
        System.out.println(" 5. View Transaction History");
        System.out.println(" 6. Refresh Market Prices");
        System.out.println(" 7. Save & Exit");
        System.out.println(" 8. Exit Without Saving");
        System.out.println("───────────────────────────────────");
    }

    private void displayMarket() {
        System.out.println(market.formatMarketDisplay());
    }

    private void handleBuy() {
        displayMarket();
        System.out.println();
        String symbol = ConsoleInput.readNonEmptyString(scanner, "Enter stock symbol to buy (e.g., RELIANCE): ");
        int quantity = ConsoleInput.readPositiveInt(scanner, "Enter number of shares to buy: ");

        String result = tradingEngine.buyShares(user, symbol, quantity);
        System.out.println(result);

        if (result.startsWith("BUY executed")) {
            autoSave();
        }
    }

    private void handleSell() {
        if (user.getPortfolio().isEmpty()) {
            System.out.println("Your portfolio is empty. There are no shares to sell.");
            return;
        }

        displayPortfolioSummary();
        System.out.println();
        String symbol = ConsoleInput.readNonEmptyString(scanner, "Enter stock symbol to sell: ");
        int quantity = ConsoleInput.readPositiveInt(scanner, "Enter number of shares to sell: ");

        String result = tradingEngine.sellShares(user, symbol, quantity);
        System.out.println(result);

        if (result.startsWith("SELL executed")) {
            autoSave();
        }
    }

    private void displayPortfolio() {
        displayPortfolioSummary();
    }

    /**
     * Renders mark-to-market portfolio analytics:
     * holdings value, cost basis, unrealized P&amp;L, and total net worth.
     */
    private void displayPortfolioSummary() {
        System.out.println();
        System.out.println("══════════════ Portfolio: " + user.getUsername() + " ══════════════");
        System.out.printf("Cash Balance:           %s%n", CurrencyFormatter.format(user.getCashBalance()));

        List<Holding> holdings = user.getPortfolio().getAllHoldings();
        if (holdings.isEmpty()) {
            System.out.println("Holdings:               (none)");
            System.out.printf("Total Portfolio Value:  %s%n", CurrencyFormatter.format(user.getCashBalance()));
            System.out.println("══════════════════════════════════════════════════════════════");
            return;
        }

        BigDecimal holdingsMarketValue = user.getPortfolio().getHoldingsMarketValue(market);
        BigDecimal totalCostBasis = user.getPortfolio().getTotalCostBasis();
        BigDecimal unrealizedGainLoss = user.getPortfolio().getUnrealizedGainLoss(market);
        BigDecimal totalValue = user.getTotalPortfolioValue(market);

        System.out.println();
        System.out.println(String.format("%-10s %8s %14s %14s %16s %16s",
                "SYMBOL", "SHARES", "AVG COST", "MKT PRICE", "MKT VALUE", "UNREAL P&L"));
        System.out.println("-".repeat(80));

        for (Holding holding : holdings) {
            Stock stock = market.getStock(holding.getSymbol());
            BigDecimal marketPrice = stock.getCurrentPrice();
            BigDecimal marketValue = holding.getMarketValue(marketPrice);
            BigDecimal positionPnl = holding.getUnrealizedGainLoss(marketPrice);
            String pnlSign = positionPnl.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";

            System.out.printf("%-10s %8d %14s %14s %14s %s%14s%n",
                    holding.getSymbol(),
                    holding.getQuantity(),
                    CurrencyFormatter.format(holding.getAverageCostPerShare()),
                    CurrencyFormatter.format(marketPrice),
                    CurrencyFormatter.format(marketValue),
                    pnlSign,
                    CurrencyFormatter.formatUnsigned(positionPnl));
        }

        System.out.println("-".repeat(80));
        System.out.printf("Holdings Market Value:  %s%n", CurrencyFormatter.format(holdingsMarketValue));
        System.out.printf("Total Cost Basis:       %s%n", CurrencyFormatter.format(totalCostBasis));
        System.out.printf("Unrealized Gain/Loss:   %s%s%n",
                formatSigned(unrealizedGainLoss),
                CurrencyFormatter.formatUnsigned(unrealizedGainLoss));

        if (totalCostBasis.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal returnPercent = unrealizedGainLoss
                    .divide(totalCostBasis, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            System.out.printf("Unrealized Return:      %s%%%n", returnPercent.setScale(2, RoundingMode.HALF_UP));
        }

        System.out.printf("Total Portfolio Value:  %s%n", CurrencyFormatter.format(totalValue));
        System.out.println("══════════════════════════════════════════════════════════════");
    }

    private void displayTransactionHistory() {
        List<Transaction> history = user.getTransactionHistory();
        System.out.println();
        System.out.println("══════════════ Transaction History ══════════════");

        if (history.isEmpty()) {
            System.out.println("No transactions recorded yet.");
        } else {
            for (Transaction transaction : history) {
                System.out.println(transaction);
            }
            System.out.printf("%nTotal transactions: %d%n", history.size());
        }
        System.out.println("═════════════════════════════════════════════════");
    }

    private void refreshMarketPrices() {
        market.simulatePriceMovement();
        System.out.println("Market prices updated with simulated NSE/BSE fluctuations.");
        displayMarket();
    }

    private void autoSave() {
        try {
            persistenceManager.saveUser(user);
        } catch (IOException ex) {
            System.out.println("Warning: could not auto-save data — " + ex.getMessage());
        }
    }

    private void saveAndExit() {
        try {
            persistenceManager.saveUser(user);
            System.out.println("Portfolio and transaction history saved successfully.");
            System.out.println("Goodbye, " + user.getUsername() + "!");
        } catch (IOException ex) {
            System.out.println("Error saving data: " + ex.getMessage());
            System.out.println("Your session data may not have been persisted.");
        }
    }

    private static String formatSigned(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) >= 0) {
            return "+";
        }
        return "-";
    }
}
