package com.ved.librarymanagementsystem;
import jakarta.persistence.*;

@Entity
public class Author {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String authorName;
    @Column(length = 2000) private String biography;
    private int noOfBookPublished;
    protected Author() {}
    public Author(String name, String bio, int count) { authorName = name; biography = bio; noOfBookPublished = count; }
    public Long getId() { return id; }
    public String getAuthorName() { return authorName; }
    public String getBiography() { return biography; }
    public int getNoOfBookPublished() { return noOfBookPublished; }
}
