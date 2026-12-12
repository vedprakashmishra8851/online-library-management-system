package com.ved.librarymanagementsystem;
import jakarta.persistence.*;

@Entity @Table(name = "members")
public abstract class User {
    @Id private String userId;
    private String name;
    @OneToOne private LibraryItem borrowedItem;
    private String passwordHash;
    @com.fasterxml.jackson.annotation.JsonIgnore public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String hash) { passwordHash = hash; }
    protected User() {}
    protected User(String userId, String name) { this.userId = userId; this.name = name; }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public LibraryItem getBorrowedItem() { return borrowedItem; }
    public String getRole() { return getClass().getSimpleName(); }

    public void borrow(LibraryItem item) {
        if (borrowedItem != null) throw Errors.bad(name + " already has an item. Return it first.");
        if (!item.isAvailable()) throw Errors.bad(item.getTitle() + " is not available.");
        item.borrowItem();
        borrowedItem = item;
    }
    public void returnItem() {
        if (borrowedItem == null) throw Errors.bad(name + " has no borrowed item.");
        borrowedItem.returnItem();
        borrowedItem = null;
    }
}
