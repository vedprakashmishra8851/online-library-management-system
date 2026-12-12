package com.ved.librarymanagementsystem;
import jakarta.persistence.Entity;

@Entity
public class Student extends User {
    protected Student() {}
    public Student(String id, String name) { super(id, name); }
    @Override public void borrow(LibraryItem item) {
        if (!(item instanceof Book)) throw Errors.bad("Students cannot borrow magazines.");
        super.borrow(item);
    }
}
