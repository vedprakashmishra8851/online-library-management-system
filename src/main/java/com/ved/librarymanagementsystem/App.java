package com.ved.librarymanagementsystem;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class App {
    public static void main(String[] args) { SpringApplication.run(App.class, args); }

    @Bean
    CommandLineRunner seed(AuthorRepo authors, ItemRepo items) {
        return args -> {
            if (authors.count() + items.count() > 0) return;
            Author a = authors.save(new Author("Kathy Sierra", "Co-author of the Head First series", 3));
            items.save(new Book("Java001", "Head First Java", a));
            items.save(new Book("java002", "Head First Java Design Pattern", a));
            items.save(new Magazine("Mag001", "AI Evaluation", 10));
        };
    }
}
