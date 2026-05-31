/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package library.management.system;
import services.LibrarySystem;
import models.LibraryUser;
import java.util.Scanner;

public class LibraryManagementSystem {
    public static void main(String[] args) {
        
        Scanner scanner = new Scanner(System.in); // Console string scanner [cite: 135, 186]
        LibrarySystem lms = new LibrarySystem();

        // 1. Bootstrapping Layer [cite: 209]
        System.out.print("Initializing system elements: [=");
        for (int i = 0; i < 15; i++) {
            try { Thread.sleep(60); System.out.print("="); } catch (InterruptedException e) { }
        }
        System.out.println("] Ready."); // Visual execution sequence tracker [cite: 207]

        lms.loadDataFromFlatFiles();
        lms.injectMockRecords(); // Ensures workspace stays populated if text files are blank

        LibraryUser sessionUser = null;
        boolean runtimeActive = true;

        System.out.println("\n==============================================");
        System.out.println("  WELCOME TO INTELLECT-PRO LIBRARY MANAGER");
        System.out.println("==============================================");

        // 2. Access Authorization Controller Authentication Step [cite: 121, 210]
        while (sessionUser == null) {
            System.out.println("\n--- Secure Session Authentication Terminal ---");
            System.out.print("Enter Unique System Account ID (or type 'EXIT'): ");
            String idInput = scanner.nextLine().trim();

            if (idInput.equalsIgnoreCase("EXIT")) {
                runtimeActive = false;
                break;
            }

            System.out.print("Enter Alphanumeric Password String: ");
            String passInput = scanner.nextLine().trim();

            // Special Admin Overriding Hook Configuration for Faculty/Librarians [cite: 205]
            if (idInput.equalsIgnoreCase("ADMIN") && passInput.equals("ADMIN123")) {
                System.out.println("\n[Authorized] Master Admin Administrative Account Status Verified.");
                break; 
            }

            LibraryUser matched = lms.findUserByID(idInput);
            if (matched != null && matched.verifyPassword(passInput)) {
                sessionUser = matched;
                System.out.println("\n[Authorized] Welcome back, user profile: " + sessionUser.getName());
            } else {
                System.out.println("[Access Terminated] Invalid credentials provided. Try again.");
            }
        }

        // 3. Command Switch Loop Processing Sequence [cite: 185, 211]
        while (runtimeActive) {
            try { // Exception boundaries [cite: 64, 227]
                System.out.println("\n=================================");
                System.out.println("        SYSTEM UTILITY MENU      ");
                System.out.println("=================================");
                System.out.println("1. Display Comprehensive Asset Catalog");
                System.out.println("2. Search Resource Items by Keyword Match");
                System.out.println("3. Search Resource Items by Strict Integer ID");
                System.out.println("4. Issue / Checkout Resource Element");
                System.out.println("5. Return Resource Element (Process Fines)");
                System.out.println("6. Graceful System Power-Down Shutdown");
                System.out.print("\nSelect Option Index (1-6): ");

                String rawInput = scanner.nextLine();
                int selection = Integer.parseInt(rawInput); // Dynamic validation tracking parsing failures

                switch (selection) { // Switch router [cite: 185, 186]
                    case 1:
                        lms.displayFullCatalog();
                        break;
                    case 2:
                        System.out.print("Enter search text keyword: ");
                        String titleQuery = scanner.nextLine().trim();
                        lms.searchResource(titleQuery); // Maps to string query overloaded signature [cite: 161, 162]
                        break;
                    case 3:
                        System.out.print("Enter exact search index integer value: RES-");
                        int idQuery = Integer.parseInt(scanner.nextLine().trim());
                        lms.searchResource(idQuery); // Maps to integer parameter query overloaded signature [cite: 161, 162]
                        break;
                    case 4:
                        System.out.print("Enter borrowing Member Account ID String: ");
                        String uId = scanner.nextLine().trim();
                        System.out.print("Enter asset tracking Resource ID String (e.g. RES-1): ");
                        String rId = scanner.nextLine().trim();
                        System.out.print("Enter current timestamp string marker: ");
                        String date = scanner.nextLine().trim();
                        lms.executeCheckout(uId, rId, date);
                        break;
                    case 5:
                        System.out.print("Enter active circulation Transaction ID (e.g. TXN-1001): ");
                        String tId = scanner.nextLine().trim();
                        System.out.print("Enter simulated days elapsed since initial checkout calculation: ");
                        int days = Integer.parseInt(scanner.nextLine().trim());
                        lms.executeReturn(tId, days);
                        break;
                    case 6:
                        System.out.println("\nInitiating terminal state serialization routine...");
                        runtimeActive = false;
                        break;
                    default:
                        System.out.println("Selected index out of menu boundary values. Choose 1 through 6.");
                }
            } catch (NumberFormatException nfe) {
                System.out.println("[Input Fault Exception Intercepted] Console parsing requires numbers only.");
            } catch (Exception e) {
                System.out.println("An unexpected runtime exception was isolated: " + e.getMessage());
            }
        }

        // 4. Persistence Layer Serialization & Complete Memory Cleanup Step [cite: 213]
        lms.saveDataToFlatFiles();
        System.out.println("State serialization synchronized with local disk storage files. Goodbye!");
        scanner.close();
    }
}
