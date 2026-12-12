package com.ved.librarymanagementsystem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepo extends JpaRepository<LibraryItem, String> {
    boolean existsByItemIdIgnoreCase(String itemId);

    @org.springframework.data.jpa.repository.Query("select count(b) from Book b where b.author.id = ?1") long booksBy(Long authorId);
}
