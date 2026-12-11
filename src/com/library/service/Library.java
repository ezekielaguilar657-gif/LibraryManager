package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// manages the collection of books and magazines
public class Library {
    private final ArrayList<LibraryItem> items;
    private int nextId;

    public Library() {
        items = new ArrayList<>();
        nextId = 1;
        loadSampleItems();
    }

    // pre-load a few varied items so the table is not empty on startup
    private void loadSampleItems() {
        addBook("Smaller and Smaller Circles", "F.H. Batacan", "Mystery", 2002);
        addBook("Project Hail Mary", "Andy Weir", "Sci-Fi", 2021);
        addBook("The Shadow of the Wind", "Carlos Ruiz Zafon", "Mystery", 2001);
        addBook("The Design of Everyday Things", "Don Norman", "Technology", 1988);
        addBook("Norwegian Wood", "Haruki Murakami", "Fiction", 1987);
        addMagazine("National Geographic", 245, 2024);
        addMagazine("WIRED", 312, 2025);

        // mark one item as borrowed to test status display
        items.get(1).borrow("Marco Reyes");
    }

    public Book addBook(String title, String author, String genre, int year) {
        Book book = new Book(nextId, title, author, genre, year);
        items.add(book);
        nextId++;
        return book;
    }

    public Magazine addMagazine(String title, int issueNumber, int year) {
        Magazine magazine = new Magazine(nextId, title, issueNumber, year);
        items.add(magazine);
        nextId++;
        return magazine;
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
        if (item.getId() >= nextId) {
            nextId = item.getId() + 1;
        }
    }

    public boolean remove(int id) {
        LibraryItem item = findById(id);
        if (item != null) {
            items.remove(item);
            return true;
        }
        return false;
    }

    public void updateBook(int id, String title, String author, String genre, int year) {
        LibraryItem item = findById(id);
        if (!(item instanceof Book)) {
            throw new IllegalArgumentException("Selected item is not a book.");
        }
        Book book = (Book) item;
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setYear(year);
    }

    public void updateMagazine(int id, String title, int issueNumber, int year) {
        LibraryItem item = findById(id);
        if (!(item instanceof Magazine)) {
            throw new IllegalArgumentException("Selected item is not a magazine.");
        }
        Magazine magazine = (Magazine) item;
        magazine.setTitle(title);
        magazine.setIssueNumber(issueNumber);
        magazine.setYear(year);
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    // filters items by matching keyword against title or author
    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }

        String lowerKeyword = keyword.trim().toLowerCase();
        List<LibraryItem> results = new ArrayList<>();

        for (LibraryItem item : items) {
            boolean matchesTitle = item.getTitle().toLowerCase().contains(lowerKeyword);
            boolean matchesAuthor = false;

            if (item instanceof Book) {
                Book book = (Book) item;
                matchesAuthor = book.getAuthor().toLowerCase().contains(lowerKeyword);
            }

            if (matchesTitle || matchesAuthor) {
                results.add(item);
            }
        }
        return results;
    }

    public void borrowItem(int id, String borrowerName) {
        LibraryItem item = findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }
        item.borrow(borrowerName);
    }

    public void returnItem(int id) {
        LibraryItem item = findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }
        item.returnItem();
    }

    // saves the current collection to a CSV file using FileWriter
    public void saveToFile(File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("TYPE,ID,TITLE,AUTHOR_OR_ISSUE,GENRE,YEAR,BORROWED,BORROWER\n");
            for (LibraryItem item : items) {
                if (item instanceof Book) {
                    Book b = (Book) item;
                    writer.write("BOOK,"
                            + b.getId() + ","
                            + cleanText(b.getTitle()) + ","
                            + cleanText(b.getAuthor()) + ","
                            + cleanText(b.getGenre()) + ","
                            + b.getYear() + ","
                            + b.isBorrowed() + ","
                            + cleanText(b.getBorrowerName()) + "\n");
                } else if (item instanceof Magazine) {
                    Magazine m = (Magazine) item;
                    writer.write("MAGAZINE,"
                            + m.getId() + ","
                            + cleanText(m.getTitle()) + ","
                            + m.getIssueNumber() + ","
                            + "Magazine,"
                            + m.getYear() + ","
                            + m.isBorrowed() + ","
                            + cleanText(m.getBorrowerName()) + "\n");
                }
            }
        }
    }

    // loads items from a CSV file using Scanner
    public void loadFromFile(File file) throws IOException {
        ArrayList<LibraryItem> loadedItems = new ArrayList<>();
        int highestId = 0;

        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextLine()) {
                scanner.nextLine(); // skip header row
            }

            int lineNumber = 1;
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 8) {
                    throw new IllegalArgumentException("Invalid CSV format at line " + lineNumber);
                }

                String type = parts[0].trim();
                int id = Integer.parseInt(parts[1].trim());
                String title = parts[2].trim();
                int year = Integer.parseInt(parts[5].trim());
                boolean borrowed = Boolean.parseBoolean(parts[6].trim());
                String borrower = parts[7].trim();

                LibraryItem item;
                if (type.equalsIgnoreCase("BOOK")) {
                    String author = parts[3].trim();
                    String genre = parts[4].trim();
                    item = new Book(id, title, author, genre, year);
                } else if (type.equalsIgnoreCase("MAGAZINE")) {
                    int issueNumber = Integer.parseInt(parts[3].trim());
                    item = new Magazine(id, title, issueNumber, year);
                } else {
                    throw new IllegalArgumentException("Unknown item type at line " + lineNumber);
                }

                item.setBorrowStatus(borrowed, borrower);
                loadedItems.add(item);

                if (id > highestId) {
                    highestId = id;
                }
            }
        }

        items.clear();
        items.addAll(loadedItems);
        nextId = highestId + 1;
    }

    // replaces commas so CSV columns stay aligned
    private String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ").trim();
    }
}
