package com.library.model;

// abstract base class for all items in the library
public abstract class LibraryItem implements Borrowable {
    private final int id;
    private String title;
    private int year;
    private boolean borrowed;
    private String borrowerName;

    public LibraryItem(int id, String title, int year) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be greater than 0.");
        }
        this.id = id;
        setTitle(title);
        setYear(year);
        this.borrowed = false;
        this.borrowerName = "";
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        // reject blank titles
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        // year has to be between 1450 and current year
        if (year < 1450 || year > 2026) {
            throw new IllegalArgumentException("Year must be between 1450 and 2026.");
        }
        this.year = year;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("This item is already borrowed.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.borrowed = true;
        this.borrowerName = name.trim();
    }

    @Override
    public void returnItem() {
        this.borrowed = false;
        this.borrowerName = "";
    }

    // helper used when loading saved items from a file
    public void setBorrowStatus(boolean borrowed, String borrowerName) {
        this.borrowed = borrowed;
        if (borrowed && borrowerName != null) {
            this.borrowerName = borrowerName.trim();
        } else {
            this.borrowerName = "";
        }
    }

    // subclasses must implement their own details format
    public abstract String getDetails();

    @Override
    public String toString() {
        String status = borrowed ? "Borrowed by " + borrowerName : "Available";
        return "[" + id + "] " + title + " (" + year + ") - " + status;
    }
}
