package models;

public class DigitalMedia extends LibraryResource {
    private double fileSizeInMB;
    private String accessURL;

    public DigitalMedia(String resourceID, String title, String publisher, int totalCopies, int currentCheckedOut, double fileSizeInMB, String accessURL) {
        super(resourceID, title, publisher, totalCopies, currentCheckedOut);
        this.fileSizeInMB = fileSizeInMB;
        this.accessURL = accessURL;
    }

    @Override
    public double calculateOverdueFine(int daysOverdue) {
        // Digital media has a higher penalty of 50 Rupees per day [cite: 126, 167]
        return daysOverdue * 50.0;
    }

    @Override
    public void displayCatalogCard() {
        System.out.println("[DIGITAL MEDIA] ID: " + resourceID + " | Title: " + title);
        System.out.println("  Size: " + fileSizeInMB + " MB | Link: " + accessURL + " | Access Slots: " + getAvailableStock());
    }
}