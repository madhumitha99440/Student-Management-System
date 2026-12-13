import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BankService bankService = new BankService();
        Scanner scanner = new Scanner(System.in);

        // Seed two sample accounts for quick testing
        Account a1 = bankService.createAccount("Arjun", "SAVINGS", 1234, 5000.0);
        Account a2 = bankService.createAccount("Meera", "CURRENT", 4321, 10000.0);
        System.out.println("Sample Accounts Created: " + a1.getAccountNumber() + " (PIN 1234) & " + a2.getAccountNumber() + " (PIN 4321)");

        boolean running = true;
        while (running) {
            System.out.println("\n--- Banking Ledger Menu ---");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer Funds");
            System.out.println("5. View Transaction Statement");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1 -> {
                        System.out.print("Holder Name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Type (SAVINGS / CURRENT): ");
                        String type = scanner.nextLine().trim();
                        System.out.print("4-digit PIN: ");
                        int pin = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Initial Deposit: ");
                        double init = Double.parseDouble(scanner.nextLine().trim());
                        Account created = bankService.createAccount(name, type, pin, init);
                        System.out.println("Created Account ID: " + created.getAccountNumber());
                    }
                    case 2 -> {
                        System.out.print("Account ID: ");
                        String accId = scanner.nextLine().trim();
                        System.out.print("Amount to deposit: ");
                        double amt = Double.parseDouble(scanner.nextLine().trim());
                        bankService.getAccount(accId).deposit(amt);
                        System.out.println("Deposit successful. New Balance: " + bankService.getAccount(accId).getBalance());
                    }
                    case 3 -> {
                        System.out.print("Account ID: ");
                        String accId = scanner.nextLine().trim();
                        System.out.print("PIN: ");
                        int pin = Integer.parseInt(scanner.nextLine().trim());
                        Account acc = bankService.getAccount(accId);
                        if (!acc.verifyPin(pin)) {
                            System.out.println("Invalid PIN.");
                            break;
                        }
                        System.out.print("Amount to withdraw: ");
                        double amt = Double.parseDouble(scanner.nextLine().trim());
                        acc.withdraw(amt);
                        System.out.println("Withdrawal successful. New Balance: " + acc.getBalance());
                    }
                    case 4 -> {
                        System.out.print("From Account ID: ");
                        String from = scanner.nextLine().trim();
                        System.out.print("To Account ID: ");
                        String to = scanner.nextLine().trim();
                        System.out.print("Sender PIN: ");
                        int pin = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Amount to transfer: ");
                        double amt = Double.parseDouble(scanner.nextLine().trim());
                        bankService.transfer(from, to, pin, amt);
                        System.out.println("Transfer completed successfully.");
                    }
                    case 5 -> {
                        System.out.print("Account ID: ");
                        String accId = scanner.nextLine().trim();
                        System.out.println("Balance: " + bankService.getAccount(accId).getBalance());
                        bankService.getStatement(accId).forEach(System.out::println);
                    }
                    case 6 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InsufficientFundsException | IllegalArgumentException | SecurityException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Invalid input. Please try again.");
            }
        }
        scanner.close();
    }
}
