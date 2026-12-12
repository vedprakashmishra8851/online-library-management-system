package com.ved.librarymanagementsystem;
import java.util.List;
import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api") @Transactional
public class ApiController {
    private final AuthorRepo authors;
    private final ItemRepo items;
    private final UserRepo users;
    private final PasswordEncoder encoder;
    ApiController(AuthorRepo a, ItemRepo i, UserRepo u, PasswordEncoder e) { authors = a; items = i; users = u; encoder = e; }

    @org.springframework.beans.factory.annotation.Value("${PROFESSOR_CODE:}") private String professorCode;
    record Registration(String role, String userId, String name, String password, String code) {}

    @GetMapping("/csrf") java.util.Map<String, String> csrf(CsrfToken token) {
        return java.util.Map.of("token", token.getToken());
    }
    @PostMapping("/register") void register(@RequestBody Registration f) {
        if ("Professor".equals(f.role()) && (professorCode.isBlank() || !professorCode.equals(f.code())))
            throw Errors.bad("Wrong professor code. Ask the librarian.");
        addUser(new UserForm(f.role(), f.userId(), f.name(), f.password()));
    }

    record Me(String name, boolean admin, String role, LibraryItem borrowed) {}
    record PasswordForm(String password) {}

    @GetMapping("/me") Me me(Principal p, CsrfToken token) {
        token.getToken(); // writes the CSRF cookie
        if (p.getName().equals("admin")) return new Me("Librarian", true, "Librarian", null);
        User u = user(p.getName());
        return new Me(u.getName(), false, u.getRole(), u.getBorrowedItem());
    }
    @PostMapping("/my/borrow/{itemId}") void borrowMine(Principal p, @PathVariable String itemId) { user(p.getName()).borrow(item(itemId)); }
    @PostMapping("/my/return") void returnMine(Principal p) { user(p.getName()).returnItem(); }
    @PostMapping("/my/password") void password(Principal p, @RequestBody PasswordForm f) { user(p.getName()).setPasswordHash(hash(f.password())); }

    private String hash(String password) {
        if (password == null || password.length() < 8 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw Errors.bad("Use a password of 8 to 72 characters.");
        return encoder.encode(password);
    }

    record AuthorForm(String name, String biography, int published) {}
    record ItemForm(String type, String itemId, String title, Long authorId, Integer issueNo) {}
    record UserForm(String role, String userId, String name, String password) {}

    @GetMapping("/authors") List<Author> authors() { return authors.findAll(); }
    @GetMapping("/items") List<LibraryItem> items() { return items.findAll(); }
    @GetMapping("/users") List<User> users() { return users.findAll(); }

    @PostMapping("/authors") void addAuthor(@RequestBody AuthorForm f) {
        authors.save(new Author(need(f.name()), f.biography(), f.published()));
    }
    @PostMapping("/items") void addItem(@RequestBody ItemForm f) {
        String id = need(f.itemId()), title = need(f.title());
        if (items.existsByItemIdIgnoreCase(id)) throw Errors.bad("Item ID " + id + " is already used.");
        if ("Book".equals(f.type())) {
            if (f.authorId() == null) throw Errors.bad("Choose an author.");
            items.save(new Book(id, title, authors.findById(f.authorId()).orElseThrow(() -> Errors.bad("Author not found."))));
        } else {
            if (f.issueNo() == null || f.issueNo() < 1) throw Errors.bad("Enter an issue number.");
            items.save(new Magazine(id, title, f.issueNo()));
        }
    }
    @PostMapping("/users") void addUser(@RequestBody UserForm f) {
        String id = need(f.userId()), name = need(f.name());
        if (users.existsByUserIdIgnoreCase(id)) throw Errors.bad("Member ID " + id + " is already used.");
        if (id.equalsIgnoreCase("admin")) throw Errors.bad("That ID is reserved.");
        User u = "Professor".equals(f.role()) ? new Professor(id, name) : new Student(id, name);
        u.setPasswordHash(hash(f.password()));
        users.save(u);
    }

    @DeleteMapping("/authors/{id}") void removeAuthor(@PathVariable Long id) {
        if (items.booksBy(id) > 0) throw Errors.bad("Remove this author's books first.");
        authors.deleteById(id);
    }
    @DeleteMapping("/items/{id}") void removeItem(@PathVariable String id) {
        LibraryItem item = item(id);
        if (!item.isAvailable()) throw Errors.bad("This item is on loan. Return it first.");
        items.delete(item);
    }
    @DeleteMapping("/users/{id}") void removeUser(@PathVariable String id) {
        User u = user(id);
        if (u.getBorrowedItem() != null) throw Errors.bad("Return this member's item first.");
        users.delete(u);
    }

    @PostMapping("/users/{id}/borrow/{itemId}") void borrow(@PathVariable String id, @PathVariable String itemId) {
        user(id).borrow(item(itemId));
    }
    @PostMapping("/users/{id}/return") void giveBack(@PathVariable String id) { user(id).returnItem(); }

    private LibraryItem item(String id) { return items.findById(id).orElseThrow(() -> Errors.bad("Item not found.")); }
    private User user(String id) { return users.findById(id).orElseThrow(() -> Errors.bad("Member not found.")); }
    private static String need(String s) {
        if (s == null || s.isBlank()) throw Errors.bad("Fill in all required fields.");
        if (s.contains("/")) throw Errors.bad("The / character is not allowed.");
        return s.trim();
    }
}
