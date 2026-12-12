package com.ved.librarymanagementsystem;
import jakarta.persistence.Entity;

@Entity
public class Professor extends User {
    protected Professor() {}
    public Professor(String id, String name) { super(id, name); }
}
