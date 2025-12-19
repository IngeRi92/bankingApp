package service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import model.Fund;
import model.User;

public class BankingService {
    private final Scanner scanner;
    private final Map<String,User> usersByName;
    private User currentUser;
    private boolean running;
    
    public BankingService(Scanner scanner){
        this.scanner = scanner;
        this.usersByName = new HashMap<>();

        usersByName.put("Alice", new User("Alice"));
        usersByName.put("Bob", new User("Bob"));
        usersByName.put("Charlie", new User("Charlie"));
        usersByName.put("Diana", new User("Diana"));

        this.currentUser = null;
        this.running = true;
    }

    public void run(){
        while(running){
            if(currentUser == null){
                handleLogin();
            }
            else{
                showMenu();
                handleMenuChoice();
            }
        }
    }

    private String readLineOrStop(){
        if(!scanner.hasNextLine()){
            running = false;
            return null;
        }
        return scanner.nextLine().trim();
    }

    private String readLineOrCancel() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private void handleLogin(){
        System.out.print("Enter your name to login: ");
        String name = readLineOrStop();
        if (name == null) return;
        User user = usersByName.get(name);
        if(user == null){
            System.out.println("User not found. Please try again.");
            return;
        }

        currentUser = user;
        System.out.println("Welcome, " + currentUser.getName() + "!");
        System.out.println();
    }

    private void showMenu(){
        System.out.println("--- Banking App Menu ---");
        System.out.println("1. Show balance");
        System.out.println("2. Deposit money");
        System.out.println("3. Withdraw money");
        System.out.println("4. Send money to a person");
        System.out.println("5. Invest in funds");
        System.out.println("6. Transfer between accounts");
        System.out.println("7. Withdraw all investments");
        System.out.println("8. Logout");
        System.out.println("9. Exit");
    }

    private void handleMenuChoice(){
        System.out.print("Enter your choice: ");
        String input = readLineOrStop();
        if (input == null) {
            return;
        }
        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice. Please try again.");
            System.out.println();
            return;
        }
        switch(choice){
            case 1 -> showBalance();
            case 2 -> depositMoney();
            case 3 -> withdrawMoney();
            case 4 -> sendMoney();
            case 5 -> investInFunds();
            case 6 -> transferBetweenAccounts();
            case 7 -> withdrawAllInvestments();
            case 8 -> {
                    System.out.println("You have been logged out.");
                    currentUser = null;
                    }
            case 9 -> {
                    System.out.println("Thank you for using our banking app. Goodbye!");
                    running = false;
                    }
            default -> {
                System.out.println("Invalid choice. Please try again.");
                System.out.println();
            }
        }
    }

    private void showBalance() {
        currentUser.applyGrowthOnView();
        System.out.println("Savings account balance: " + formatMoney(currentUser.getSavingsAccount().getBalance()));
        System.out.println("Investment account balance:");
        System.out.println("* Not Invested: " + formatMoney(currentUser.getInvestmentAccount().getBalance()));
        for (Fund fund : Fund.values()) {
            BigDecimal fundBal = currentUser.getFundBalance(fund);
            if (fundBal.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println("* " + fund.name() + ": " + formatMoney(fundBal));
            }
        }
        System.out.println();
    }

    private void depositMoney(){
        System.out.print("Enter amount to deposit to savings account: $");
        String input = readLineOrStop();
        if (input == null) return;
        BigDecimal amount;
        try {
            amount = new BigDecimal(input);
        } catch (NumberFormatException e) {
             System.out.println();
            return;
        }
        if (currentUser.getCash().compareTo(amount)<0){
            System.out.println("Deposit failed: Insufficient cash on hand");
            System.out.println();
            return;
        }
        try {
            currentUser.setCash(currentUser.getCash().subtract(amount));
            currentUser.getSavingsAccount().deposit(amount);
            System.out.println("Deposit successful.");
            System.out.println();
        }
            catch (exception.InvalidAmountException e) {
            System.out.println("Deposit failed: amount must be positive");
            System.out.println();
        }
    }

    private void withdrawMoney() {
        System.out.print("Enter amount to withdraw from savings account: $");
        String input = readLineOrStop();
        if (input == null) return; 
        BigDecimal amount;
        try {
            amount = new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println();
            return;
        }
        try {
            currentUser.getSavingsAccount().withdraw(amount);
            currentUser.setCash(currentUser.getCash().add(amount));
            System.out.println("Withdrawal successful.");
            System.out.println();
        } catch (exception.InvalidAmountException e) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Withdrawal failed: amount must be positive");
            } else {
                System.out.println("Withdrawal failed: Insufficient funds");
            }
            System.out.println();
        }
    }

    private void sendMoney() {
        System.out.println("Available recipients:");
        for (String name : new String[]{"Alice", "Bob", "Charlie", "Diana"}) {
            if (!name.equals(currentUser.getName())) {
                System.out.println(name);
            }
        }
        System.out.print("Enter recipient's name: ");
        String recipientName = readLineOrStop();
        if (recipientName == null) return;
        User recipient = usersByName.get(recipientName);
        if (recipient == null || recipient.getName().equals(currentUser.getName())) {
            System.out.println("Invalid recipient.");
            System.out.println();
            return;
        }
        System.out.print("Enter amount to send: $");
        String amountInput = readLineOrStop();
        if (amountInput == null) return;
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountInput);
        } catch (NumberFormatException e) {
            System.out.println();
            return;
        }
        try {
            currentUser.getSavingsAccount().withdraw(amount);
            recipient.getSavingsAccount().deposit(amount);
            String amountText = amount.stripTrailingZeros().toPlainString();
            System.out.println("Sent $" + amountText + " to " + recipient.getName());
            System.out.println();
        } catch (exception.InvalidAmountException e) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Failed to send money: amount must be positive");
            } else {
                System.out.println("Failed to send money: Insufficient funds");
            }
            System.out.println();
        }
    }

    private void transferBetweenAccounts() {
        System.out.println("1. Transfer from savings to investment");
        System.out.println("2. Transfer from investment to savings");
        System.out.print("Enter your choice: ");
        String dirLine = readLineOrStop();
        if (dirLine == null) return;
        int dir;
        try {
            dir = Integer.parseInt(dirLine);
        } catch (NumberFormatException e) {
            dir = -1;
        }
        System.out.print("Enter amount to transfer: $");
        String amountLine = readLineOrStop();
        if (amountLine == null) return;
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountLine);
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
            System.out.println();
            return;
        }
        if (dir != 1 && dir != 2) {
            System.out.println("Invalid choice.");
            System.out.println();
            return;
        }
        try {
            if (dir == 1) {
                currentUser.getSavingsAccount().withdraw(amount);
                currentUser.getInvestmentAccount().deposit(amount);
            } else {
                currentUser.getInvestmentAccount().withdraw(amount);
                currentUser.getSavingsAccount().deposit(amount);
            }
            String amountText = amount.stripTrailingZeros().toPlainString();
            if (dir == 1) {
                System.out.println("Successfully transferred $" + amountText + " to investment account.");
            } else {
                System.out.println("Successfully transferred $" + amountText + " to savings account.");
            }
            System.out.println();
        } catch (exception.InvalidAmountException e) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Transfer failed: amount must be positive");
            } else {
                System.out.println("Transfer failed: Insufficient funds");
            }
            System.out.println();
        }
    }

    private void investInFunds() {
        System.out.println("Available funds:");
        System.out.println("LOW_RISK");
        System.out.println("MEDIUM_RISK");
        System.out.println("HIGH_RISK");
        System.out.print("Enter fund to invest in: ");
        String fundInput = readLineOrCancel();
        if (fundInput == null) {
            System.out.println();
            return;
        }
        Fund fund;
        try {
            fund = Fund.valueOf(fundInput.trim());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid fund.");
            System.out.println();
            return;
        }
        System.out.print("Enter amount to invest: $");
        String amountInput = readLineOrStop();
        if (amountInput == null) return;
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountInput);
        } catch (NumberFormatException e) {
            System.out.println();
            return;
        }
        try {
            currentUser.getInvestmentAccount().withdraw(amount);
            BigDecimal currentFund = currentUser.getFundBalance(fund);
            currentUser.setFundBalance(fund, currentFund.add(amount));
            String amountText = amount.stripTrailingZeros().toPlainString();
            System.out.println("Successfully invested $" + amountText + " in " + fund.name() + " fund");
            System.out.println();
        } catch (exception.InvalidAmountException e) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Failed to invest: amount must be positive");
            } else {
                System.out.println("Failed to invest: Insufficient funds");
            }
            System.out.println();
        }
    }

    private void withdrawAllInvestments(){
        BigDecimal total = BigDecimal.ZERO;
        for(Fund fund: Fund.values()){
            BigDecimal amountInFund = currentUser.getFundBalance(fund);
            if(amountInFund.compareTo(BigDecimal.ZERO)>0){
                total = total.add(amountInFund);
                currentUser.setFundBalance(fund, BigDecimal.ZERO);
            }
        }
        if(total.compareTo(BigDecimal.ZERO)>0){
            try {
                currentUser.getInvestmentAccount().deposit(total);
            } catch (exception.InvalidAmountException e) {
            }
        }
        System.out.println("All investments have been withdrawn and added to your investment account balance.");
        System.out.println();
    }

    private String formatMoney(BigDecimal amount) {
        return "$" + amount.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}