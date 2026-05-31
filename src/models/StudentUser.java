package models;

public class StudentUser extends LibraryUser {
    public StudentUser(String userID, String name, String password, double fineBalance) {
        super(userID, name, password, fineBalance);
    }

    @Override
    public int getMaxBorrowLimit() { return 3; } // Up to 3 books allowed [cite: 122, 154]

    @Override
    public int getMaxBorrowDays() { return 14; } // Max 14 lending days
}