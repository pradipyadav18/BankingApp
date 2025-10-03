package ExecutorService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

class Bank implements Runnable {
    private static int balance = 1000; // Shared bank account balance
    private final String name;
    private final int amount;

    public Bank(String name, int amount) {
        // Check for valid inputs
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.name = name;
        this.amount = amount;
    }

    public void withdraw(String name, int amount) {
        // Check if there's enough money in the account
        if (amount > balance) {
            System.out.println("Sorry, " + name + "! Not enough balance to withdraw " + amount +
                    ". Current balance: " + balance + ", Thread: " + Thread.currentThread().getName());
        } else {
            balance -= amount;
            System.out.println(name + " withdrew " + amount + " successfully. " +
                    "New balance: " + balance + ", Thread: " + Thread.currentThread().getName());
        }
    }

    @Override
    public void run() {
        withdraw(name, amount);
    }
}

public class Banking {
    public static void main(String[] args) {
        // Create a single-threaded executor to process tasks one by one
        ExecutorService service = Executors.newSingleThreadExecutor();

        // List of people and their withdrawal amounts
        String[] names = {"Aman", "Vijay", "Kamal", "Pradip", "Pankaj", "Arusi", "Akansha", "Manoj", "Saroj"};
        int baseAmount = 100; // Each person tries to withdraw a fixed amount

        try {
            // Submit withdrawal tasks for each person
            for (int i = 0; i < names.length; i++) {
                Bank bank = new Bank(names[i], baseAmount);
                service.submit(bank);
            }
        } finally {
            // Stop accepting new tasks
            service.shutdown();
        }
//        service.shutdown();

        try {
            // Wait for all tasks to finish (up to 60 seconds)
            if (!service.awaitTermination(60, TimeUnit.SECONDS)) {
                System.out.println("Tasks took too long to finish!");
                service.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("Program interrupted: " + e.getMessage());
            service.shutdownNow();
        }
    }
}