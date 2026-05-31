/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package services;

import models.*;
import java.io.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class LibrarySystem {
    // Composition: Internal components are controlled exclusively by the parent [cite: 171]
    private ArrayList<LibraryResource> catalog;
    private ArrayList<LibraryUser> users;
    private ArrayList<TransactionRecord> transactions;
    private Queue<String> holdQueue; // LinkedList implementation representing resource waitlists [cite: 139, 204]

    public LibrarySystem() {
        catalog = new ArrayList<>();
        users = new ArrayList<>();
        transactions = new ArrayList<>();
        holdQueue = new LinkedList<>();
    }

    // --- Data Persistence Layer (Tokenized File IO Serialization) [cite: 136, 137, 206] ---
    
    public void loadDataFromFlatFiles() {
        // 1. Parse Users Database File [cite: 137]
        try (BufferedReader br = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split(",");
                String type = tokens[0];
                String id = tokens[1];
                String name = tokens[2];
                String pass = tokens[3];
                double fine = Double.parseDouble(tokens[4]);

                if (type.equalsIgnoreCase("STUDENT")) {
                    users.add(new StudentUser(id, name, pass, fine));
                } else if (type.equalsIgnoreCase("FACULTY")) {
                    users.add(new FacultyUser(id, name, pass, fine));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("[System Initialization] Users registry not found. Creating a blank file.");
        } catch (IOException e) {
            System.out.println("Exception parsed during execution: " + e.getMessage());
        }

        // 2. Parse Catalog Inventory File [cite: 137]
        try (BufferedReader br = new BufferedReader(new FileReader("books.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split(",");
                String type = tokens[0];
                String id = tokens[1];
                String title = tokens[2];
                String pub = tokens[3];
                int total = Integer.parseInt(tokens[4]);
                int checkedOut = Integer.parseInt(tokens[5]);

                if (type.equalsIgnoreCase("BOOK")) {
                    catalog.add(new PhysicalBook(id, title, pub, total, checkedOut, tokens[6], tokens[7]));
                } else if (type.equalsIgnoreCase("DIGITAL")) {
                    catalog.add(new DigitalMedia(id, title, pub, total, checkedOut, Double.parseDouble(tokens[6]), tokens[7]));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("[System Initialization] Asset database registry not found. Creating a blank file.");
        } catch (IOException e) {
            System.out.println("Error parsing resource storage data map.");
        }

        // 3. Parse Active Transactions File [cite: 137]
        try (BufferedReader br = new BufferedReader(new FileReader("transactions.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split(",");
                String tId = tokens[0];
                String uId = tokens[1];
                String rId = tokens[2];
                String date = tokens[3];
                int days = Integer.parseInt(tokens[4]);
                boolean returned = Boolean.parseBoolean(tokens[5]);

                LibraryUser matchedUser = findUserByID(uId);
                LibraryResource matchedResource = findResourceByID(rId);

                if (matchedUser != null && matchedResource != null) {
                    transactions.add(new TransactionRecord(tId, matchedUser, matchedResource, date, days, returned));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("[System Initialization] Transaction records database clean.");
        } catch (IOException e) {
            System.out.println("Error retrieving circulation indices.");
        }
    }

    public void saveDataToFlatFiles() {
        // Write state metrics cleanly back onto text storage streams [cite: 136, 206]
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("users.txt"))) {
            for (LibraryUser u : users) {
                String type = (u instanceof StudentUser) ? "STUDENT" : "FACULTY"; // Type evaluation [cite: 153]
                bw.write(type + "," + u.getUserID() + "," + u.getName() + "," + u.getName() + "123," + u.getFineBalance());
                bw.newLine();
            }
        } catch (IOException e) { System.out.println("Failed to serialize data metrics for system users."); }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("books.txt"))) {
            for (LibraryResource r : catalog) {
                if (r instanceof PhysicalBook) {
                    PhysicalBook pb = (PhysicalBook) r;
                    bw.write("BOOK," + pb.getResourceID() + "," + pb.getTitle() + "," + pb.getPublisher() + "," + pb.getTotalCopies() + "," + pb.getCurrentCheckedOut() + "," + pb.getIsbn() + "," + "Shelf-A");
                } else if (r instanceof DigitalMedia) {
                    DigitalMedia dm = (DigitalMedia) r;
                    bw.write("DIGITAL," + dm.getResourceID() + "," + dm.getTitle() + "," + dm.getPublisher() + "," + dm.getTotalCopies() + "," + dm.getCurrentCheckedOut() + "," + "15.5" + "," + "http://cloud.library");
                }
                bw.newLine();
            }
        } catch (IOException e) { System.out.println("Failed to serialize data metrics for inventory assets."); }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("transactions.txt"))) {
            for (TransactionRecord tr : transactions) {
                bw.write(tr.getTransactionID() + "," + tr.getUser().getUserID() + "," + tr.getResource().getResourceID() + "," + tr.getIssueDate() + "," + tr.getDaysElapsed() + "," + tr.isReturned());
                bw.newLine();
            }
        } catch (IOException e) { System.out.println("Failed to synchronize active transactions file streams."); }
    }

    // --- Search Engines Engine Overloading (Compile-Time Polymorphism) [cite: 161, 162] ---
    
    public void searchResource(String queryTitle) { // Option 1: Match String parameters [cite: 162]
        System.out.println("\n--- Query Search Matching Keyphrase: \"" + queryTitle + "\" ---");
        boolean found = false;
        for (LibraryResource r : catalog) {
            if (r.getTitle().toLowerCase().contains(queryTitle.toLowerCase())) {
                r.displayCatalogCard(); // Runtime dynamic dispatch [cite: 159, 160]
                found = true;
            }
        }
        if (!found) System.out.println("No records matched the specified title.");
    }

    public void searchResource(int strictID) { // Option 2: Match primitive ID criteria [cite: 162, 200]
        String targetID = "RES-" + strictID;
        LibraryResource r = findResourceByID(targetID);
        if (r != null) {
            r.displayCatalogCard();
        } else {
            System.out.println("No system asset matches ID: " + targetID);
        }
    }

    // --- Transaction Lending Procedures [cite: 125, 202] ---
    
    public void executeCheckout(String uId, String rId, String date) {
        LibraryUser user = findUserByID(uId);
        LibraryResource resource = findResourceByID(rId);

        if (user == null || resource == null) {
            System.out.println("[Transaction Denied] Invalid identification mapping strings passed.");
            return;
        }

        // Business Logic Checks [cite: 182]
        if (user.getFineBalance() > 500.0) {
            System.out.println("[Transaction Denied] Account status locked due to high fine balances (" + user.getFineBalance() + " PKR).");
            return;
        }

        int activeLoans = 0;
        for (TransactionRecord tr : transactions) {
            if (tr.getUser().getUserID().equalsIgnoreCase(uId) && !tr.isReturned()) {
                activeLoans++;
            }
        }

        if (activeLoans >= user.getMaxBorrowLimit()) { // Privilege Ceiling verification [cite: 122, 154]
            System.out.println("[Transaction Denied] User profile loan allocation maximum reached (" + user.getMaxBorrowLimit() + ").");
            return;
        }

        if (resource.checkoutCopy()) { // Attempt allocation mutation [cite: 147]
            String tId = "TXN-" + (transactions.size() + 1001);
            transactions.add(new TransactionRecord(tId, user, resource, date, 0, false));
            System.out.println("[Success] Transaction completed successfully. Ref: " + tId);
        } else {
            System.out.println("[Out of Stock] Resource zero inventory tracking tier. Adding user to wait queue.");
            holdQueue.add(user.getUserID()); // Sequential holding line allocation [cite: 127, 204]
        }
    }

    public void executeReturn(String tId, int simulatedDaysElapsed) {
        TransactionRecord record = null;
        for (TransactionRecord tr : transactions) {
            if (tr.getTransactionID().equalsIgnoreCase(tId) && !tr.isReturned()) {
                record = tr;
                break;
            }
        }

        if (record == null) {
            System.out.println("[Error Verification] Specified transaction ref identifier matches no active elements.");
            return;
        }

        // Simulating return timeline update parameters [cite: 203, 220]
        record.getResource().returnCopy();
        record.markAsReturned();

        // Instantiate modified transaction timeline tracking metrics [cite: 126]
        TransactionRecord adjustmentRecord = new TransactionRecord(
            record.getTransactionID(), record.getUser(), record.getResource(),
            record.getIssueDate(), simulatedDaysElapsed, true
        );
        
        double outstandingFine = adjustmentRecord.processFineCalculation();
        if (outstandingFine > 0) {
            record.getUser().addFine(outstandingFine);
            System.out.println("[Overdue Item] Late assessment computed. Account debited: " + outstandingFine + " PKR.");
        } else {
            System.out.println("[Success] Resource item cataloged as returned in sound structural parameters.");
        }

        // Check Reservation Waitlists [cite: 127, 204]
        if (!holdQueue.isEmpty()) {
            String nextUserID = holdQueue.poll();
            System.out.println("[Hold Alert] Released copy held for queue reservation allocation tracking ID: " + nextUserID);
        }
    }

    // --- Utility Lookup Helper Operations ---
    
    public LibraryUser findUserByID(String uId) {
        for (LibraryUser u : users) {
            if (u.getUserID().equalsIgnoreCase(uId)) return u;
        }
        return null;
    }

    public LibraryResource findResourceByID(String rId) {
        for (LibraryResource r : catalog) {
            if (r.getResourceID().equalsIgnoreCase(rId)) return r;
        }
        return null;
    }

    public void displayFullCatalog() {
        System.out.println("\n====== SYSTEM INVENTORY CATALOG ======");
        for (LibraryResource r : catalog) {
            r.displayCatalogCard(); // Dynamic polymorphism loops [cite: 159, 180]
        }
    }

    public void injectMockRecords() { // Fallback generator if text files are missing at initialization [cite: 137]
        if (users.isEmpty()) {
            users.add(new StudentUser("STU-101", "Muhammad Salih", "salih123", 0.0));
            users.add(new StudentUser("STU-102", "Ayesha Zareef", "ayesha123", 650.0)); // Overdue baseline user [cite: 182]
            users.add(new FacultyUser("FAC-501", "Sir Talha Ahmed", "talha123", 0.0));
        }
        if (catalog.isEmpty()) {
            catalog.add(new PhysicalBook("RES-1", "Advanced Object Oriented Architecture", "McGraw-Hill", 5, 0, "978-007", "Shelf-A3"));
            catalog.add(new PhysicalBook("RES-2", "Programming Fundamentals Principles", "Pearson", 1, 0, "978-013", "Shelf-B1"));
            catalog.add(new DigitalMedia("RES-3", "Distributed Cloud Architecture PDF", "O-Reilly Open Press", 10, 0, 45.2, "https://szabist-library/dl/res3"));
        }
    }
}
