package com.vijay.demo.service;

import com.vijay.demo.dto.BookDTO;
import com.vijay.demo.entity.Author;
import com.vijay.demo.entity.Book;
import com.vijay.demo.entity.Category;
import com.vijay.demo.entity.User;
import com.vijay.demo.repo.AuthorRepo;
import com.vijay.demo.repo.BookRepo;
import com.vijay.demo.repo.CategoryRepo;
import com.vijay.demo.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

@Service
public class BookService {

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private AuthorRepo authorRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private UserRepo userRepo;

    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

    public Book getBookById(Long id) {
        Optional<Book> book = bookRepo.findById(id);
        return book.orElse(null);
    }

    public Book addBook(BookDTO bookDTO) {
        Book book = new Book();
        book.setTitle(bookDTO.getTitle());

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> user = userRepo.findByUsername(username);
        if (user.isPresent()) {
            book.setOwner(user.get());
        }

        if (bookDTO.getAuthorId() != null) {
            Optional<Author> author = authorRepo.findById(bookDTO.getAuthorId());
            if (author.isPresent()) {
                book.setAuthor(author.get());
            }
        }

        if (bookDTO.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>();
            for (Long catId : bookDTO.getCategoryIds()) {
                Optional<Category> category = categoryRepo.findById(catId);
                if (category.isPresent()) {
                    categories.add(category.get());
                }
            }
            book.setCategories(categories);
        }

        return bookRepo.save(book);
    }

    public Book updateBook(Long id, BookDTO bookDTO) {
        Optional<Book> optionalBook = bookRepo.findById(id);
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            book.setTitle(bookDTO.getTitle());

            if (bookDTO.getAuthorId() != null) {
                Optional<Author> author = authorRepo.findById(bookDTO.getAuthorId());
                if (author.isPresent()) {
                    book.setAuthor(author.get());
                }
            }

            if (bookDTO.getCategoryIds() != null) {
                Set<Category> categories = new HashSet<>();
                for (Long catId : bookDTO.getCategoryIds()) {
                    Optional<Category> category = categoryRepo.findById(catId);
                    if (category.isPresent()) {
                        categories.add(category.get());
                    }
                }
                book.setCategories(categories);
            }
            return bookRepo.save(book);
        }
        return null;
    }

    public void deleteBook(Long id) {
        bookRepo.deleteById(id);
    }

    public List<Book> findBooksByAuthor(String authorName) {
        List<Book> allBooks = bookRepo.findAll();
        List<Book> result = new ArrayList<>();
        for (Book book : allBooks) {
            if (book.getAuthor() != null && book.getAuthor().getName().equalsIgnoreCase(authorName)) {
                result.add(book);
            }
        }
        return result;
    }

    public Book patchBook(Long id, Map<String, Object> updates) {
        Optional<Book> optionalBook = bookRepo.findById(id);
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            if (updates.containsKey("title")) {
                book.setTitle((String) updates.get("title"));
            }
            return bookRepo.save(book);
        }
        return null;
    }

    public void deleteBooksByAuthor(String authorName) {
        List<Book> books = findBooksByAuthor(authorName);
        for (Book book : books) {
            bookRepo.delete(book);
        }
    }
}