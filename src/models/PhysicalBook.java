package models;

public class PhysicalBook extends LibraryResource {
    private String isbn;
    private String shelfLocation;

    public PhysicalBook(String resourceID, String title, String publisher, int totalCopies, int currentCheckedOut, String isbn, String shelfLocation) {
        super(resourceID, title, publisher, totalCopies, currentCheckedOut);
        this.isbn = isbn;
        this.shelfLocation = shelfLocation;
    }

    public String getIsbn() { return isbn; }

    @Override
    public double calculateOverdueFine(int daysOverdue) {
        // Flat rate of 20 Rupees per day overdue for books [cite: 126, 167]
        return daysOverdue * 20.0;
    }

    @Override
    public void displayCatalogCard() {
        System.out.println("[PHYSICAL BOOK] ID: " + resourceID + " | Title: " + title);
        System.out.println("  ISBN: " + isbn + " | Location: " + shelfLocation + " | Available Stock: " + getAvailableStock());
    }
}