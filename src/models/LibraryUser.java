package models;

public abstract class LibraryUser {
    protected String userID;
    protected String name;
    protected String password; // Raw string token based on terminal constraints [cite: 123, 221]
    protected double fineBalance;

    public LibraryUser(String userID, String name, String password, double fineBalance) {
        this.userID = userID;
        this.name = name;
        this.password = password;
        this.fineBalance = fineBalance;
    }

    public String getUserID() { return userID; }
    public String getName() { return name; }
    public double getFineBalance() { return fineBalance; }
    
    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void addFine(double amount) { this.fineBalance += amount; }
    public void payFine(double amount) { this.fineBalance -= amount; }

    // Abstract operational ceilings to enforce tiered privileges [cite: 122, 154]
    public abstract int getMaxBorrowLimit();
    public abstract int getMaxBorrowDays();
}