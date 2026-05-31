package models;

public class TransactionRecord {
    private String transactionID;
    private LibraryUser user;         // Aggregation: References stay intact if transaction drops [cite: 173, 174]
    private LibraryResource resource; // Aggregation
    private String issueDate;
    private int daysElapsed;          // Used to evaluate simulated runtime fine parameters [cite: 203, 220]
    private boolean isReturned;

    public TransactionRecord(String transactionID, LibraryUser user, LibraryResource resource, String issueDate, int daysElapsed, boolean isReturned) {
        this.transactionID = transactionID;
        this.user = user;
        this.resource = resource;
        this.issueDate = issueDate;
        this.daysElapsed = daysElapsed;
        this.isReturned = isReturned;
    }

    public String getTransactionID() { return transactionID; }
    public LibraryUser getUser() { return user; }
    public LibraryResource getResource() { return resource; }
    public String getIssueDate() { return issueDate; }
    public int getDaysElapsed() { return daysElapsed; }
    public boolean isReturned() { return isReturned; }

    public void markAsReturned() { this.isReturned = true; }
    
    public double processFineCalculation() {
        int limit = user.getMaxBorrowDays();
        if (daysElapsed > limit) {
            int extraDays = daysElapsed - limit;
            return resource.calculateOverdueFine(extraDays); // Runtime dynamic binding [cite: 126, 160]
        }
        return 0.0;
    }
}