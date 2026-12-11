package com.library.model;

// interface for items that can be borrowed and returned
public interface Borrowable {
    void borrow(String name);
    void returnItem();
    boolean isBorrowed();
}
