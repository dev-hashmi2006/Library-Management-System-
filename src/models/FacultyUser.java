package models;

public class FacultyUser extends LibraryUser {
    public FacultyUser(String userID, String name, String password, double fineBalance) {
        super(userID, name, password, fineBalance);
    }

    @Override
    public int getMaxBorrowLimit() { return 7; } // Extended access up to 7 books [cite: 122, 154]

    @Override
    public int getMaxBorrowDays() { return 30; } // Extended period up to 30 days
}