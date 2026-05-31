package models;
import interfaces.IBorrowable;

public abstract class LibraryResource implements IBorrowable {
    // Encapsulation: Protected attributes to allow clean inheritance [cite: 145, 149]
    protected String resourceID;
    protected String title;
    protected String publisher;
    protected int totalCopies;
    protected int currentCheckedOut;

    public LibraryResource(String resourceID, String title, String publisher, int totalCopies, int currentCheckedOut) {
        this.resourceID = resourceID;
        this.title = title;
        this.publisher = publisher;
        this.totalCopies = totalCopies;
        this.currentCheckedOut = currentCheckedOut;
    }

    // Encapsulation: Explicit validated getters [cite: 144, 147]
    public String getResourceID() { return resourceID; }
    public String getTitle() { return title; }
    public String getPublisher() { return publisher; }
    public int getAvailableStock() { return totalCopies - currentCheckedOut; }
    public int getTotalCopies() { return totalCopies; }
    public int getCurrentCheckedOut() { return currentCheckedOut; }

    // Overriding Interface Methods [cite: 147, 165]
    @Override
    public boolean checkoutCopy() {
        if (getAvailableStock() > 0) {
            currentCheckedOut++;
            return true;
        }
        return false;
    }

    @Override
    public void returnCopy() {
        if (currentCheckedOut > 0) {
            currentCheckedOut--;
        }
    }

    // Polymorphic method to be overridden by subclasses [cite: 159]
    public abstract void displayCatalogCard();
}