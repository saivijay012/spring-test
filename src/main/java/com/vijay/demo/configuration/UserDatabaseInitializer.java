package com.vijay.demo.configuration;

import com.vijay.demo.entity.Author;
import com.vijay.demo.entity.Book;
import com.vijay.demo.entity.Category;
import com.vijay.demo.entity.User;
import com.vijay.demo.repo.AuthorRepo;
import com.vijay.demo.repo.BookRepo;
import com.vijay.demo.repo.CategoryRepo;
import com.vijay.demo.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;

// Initializes the database with predefined users, authors, categories, and books.
@Configuration
public class UserDatabaseInitializer implements CommandLineRunner {

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private AuthorRepo authorRepository;

    @Autowired
    private CategoryRepo categoryRepository;

    @Autowired
    private BookRepo bookRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Ensures the entire initialization runs within a transaction
    public void run(String... args) throws Exception {

        // 1. Initialize Users
        User sai = userRepository.findByUsername("sai")
                .orElseGet(() -> userRepository.save(
                        new User(null, "sai", passwordEncoder.encode("sai123"), "admin")));

        User vijay = userRepository.findByUsername("vijay")
                .orElseGet(
                        () -> userRepository.save(new User(null, "vijay",
                                passwordEncoder.encode("vijay123"), "user")));

        User john = userRepository.findByUsername("john")
                .orElseGet(() -> userRepository
                        .save(new User(null, "john", passwordEncoder.encode("john123"),
                                "user")));

        // Edge case: A "Ghost" user who exists technically but isn't one of the main
        // ones
        User ghostUser = userRepository.findByUsername("ghost")
                .orElseGet(() -> userRepository
                        .save(new User(null, "ghost", passwordEncoder.encode("ghost123"),
                                "user")));

        System.out.println(
                "Users initialized: " + sai.getUsername() + ", " + vijay.getUsername() + ", "
                        + john.getUsername());

        // 2. Initialize Authors
        Author jkRowling = authorRepository.findAll().stream()
                .filter(a -> "J.K. Rowling".equals(a.getName()))
                .findFirst()
                .orElseGet(() -> authorRepository
                        .save(new Author(null, "J.K. Rowling", "jk.rowling@books.com", null)));

        Author georgeMartin = authorRepository.findAll().stream()
                .filter(a -> "George R.R. Martin".equals(a.getName()))
                .findFirst()
                .orElseGet(() -> authorRepository
                        .save(new Author(null, "George R.R. Martin", "grrm@books.com", null)));

        Author unknownAuthor = authorRepository.findAll().stream()
                .filter(a -> "Unknown Anonymous".equals(a.getName()))
                .findFirst()
                .orElseGet(() -> authorRepository
                        .save(new Author(null, "Unknown Anonymous", "anon@books.com", null)));

        System.out.println("Authors initialized.");

        // 3. Initialize Categories
        Category fantasy = categoryRepository.findAll().stream()
                .filter(c -> "Fantasy".equals(c.getName()))
                .findFirst()
                .orElseGet(() -> categoryRepository
                        .save(new Category(null, "Fantasy", new HashSet<>())));

        Category adventure = categoryRepository.findAll().stream()
                .filter(c -> "Adventure".equals(c.getName()))
                .findFirst()
                .orElseGet(() -> categoryRepository
                        .save(new Category(null, "Adventure", new HashSet<>())));

        Category edgeCase = categoryRepository.findAll().stream()
                .filter(c -> "EdgeCase".equals(c.getName()))
                .findFirst()
                .orElseGet(() -> categoryRepository
                        .save(new Category(null, "EdgeCase", new HashSet<>())));

        System.out.println("Categories initialized.");

        // 4. Initialize Books with Edge Cases
        if (bookRepository.count() == 0) {
            // Standard Case: Admin Owner, Multiple Categories
            Book hp1 = new Book();
            hp1.setTitle("Harry Potter and the Sorcerer's Stone");
            hp1.setAuthor(jkRowling);
            hp1.setOwner(sai);
            hp1.setCategories(new HashSet<>(Arrays.asList(fantasy, adventure)));
            bookRepository.save(hp1);

            // Standard Case: User Owner, Single Category
            Book got1 = new Book();
            got1.setTitle("A Game of Thrones");
            got1.setAuthor(georgeMartin);
            got1.setOwner(vijay);
            got1.setCategories(new HashSet<>(Arrays.asList(fantasy)));
            bookRepository.save(got1);

            // Edge Case: Book with NO Owner (Orphaned book)
            // Useful for testing admin-only cleanup or visibility
            Book orphanBook = new Book();
            orphanBook.setTitle("The Book With No Owner");
            orphanBook.setAuthor(unknownAuthor);
            orphanBook.setOwner(null); // Explicitly null
            orphanBook.setCategories(new HashSet<>(Arrays.asList(edgeCase)));
            bookRepository.save(orphanBook);

            // Edge Case: Book with NO Categories
            Book uncategorizedBook = new Book();
            uncategorizedBook.setTitle("Uncategorized Thoughts");
            uncategorizedBook.setAuthor(jkRowling);
            uncategorizedBook.setOwner(john);
            uncategorizedBook.setCategories(new HashSet<>()); // Empty set
            bookRepository.save(uncategorizedBook);

            // Edge Case: "Ghost" User Owner (simulating less common user)
            Book ghostBook = new Book();
            ghostBook.setTitle("Ghost Writer's Diary");
            ghostBook.setAuthor(unknownAuthor);
            ghostBook.setOwner(ghostUser);
            ghostBook.setCategories(new HashSet<>(Arrays.asList(fantasy)));
            bookRepository.save(ghostBook);

            // Edge Case: Extremely Long Title
            Book longTitleBook = new Book();
            longTitleBook.setTitle(
                    "This is a very very long title to test how the frontend handles overflow and text wrapping when the book title exceeds standard lengths significantly.");
            longTitleBook.setAuthor(georgeMartin);
            longTitleBook.setOwner(vijay);
            longTitleBook.setCategories(new HashSet<>(Arrays.asList(edgeCase)));
            bookRepository.save(longTitleBook);

            System.out.println("Books initialized with standard and edge case data.");
        } else {
            System.out.println("Books already exist. Skipping initialization.");
        }
    }
}
