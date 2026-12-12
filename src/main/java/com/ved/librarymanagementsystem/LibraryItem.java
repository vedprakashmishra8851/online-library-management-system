package com.ved.librarymanagementsystem;
import jakarta.persistence.*;

@Entity
public abstract class LibraryItem {
    @Id private String itemId;
    private String title;
    private boolean available = true;
    protected LibraryItem() {}
    protected LibraryItem(String itemId, String title) { this.itemId = itemId; this.title = title; }
    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public boolean isAvailable() { return available; }
    public void borrowItem() { available = false; }
    public void returnItem() { available = true; }
    public abstract String getType();
    public abstract String getDetail();
}
