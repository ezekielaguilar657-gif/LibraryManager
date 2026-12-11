package com.library.model;

// subclass representing a book in the library
public class Book extends LibraryItem {
    private String author;
    private String genre;

    public Book(int id, String title, String author, String genre, int year) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        // reject empty author names
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getDetails() {
        String status = isBorrowed() ? "Borrowed by " + getBorrowerName() : "Available";
        return "Type: Book\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Author: " + author + "\n"
                + "Genre: " + genre + "\n"
                + "Year: " + getYear() + "\n"
                + "Status: " + status;
    }

    @Override
    public String toString() {
        return super.toString() + " | Author: " + author + " | Genre: " + genre;
    }
}
