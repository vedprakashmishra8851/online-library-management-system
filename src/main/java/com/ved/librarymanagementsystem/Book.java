package com.ved.librarymanagementsystem;
import jakarta.persistence.*;

@Entity
public class Book extends LibraryItem {
    @ManyToOne private Author author;
    protected Book() {}
    public Book(String id, String title, Author author) { super(id, title); this.author = author; }
    public Author getAuthor() { return author; }
    public String getType() { return "Book"; }
    public String getDetail() { return "by " + author.getAuthorName(); }
}
