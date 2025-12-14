package com.vijay.demo.controller;

import com.vijay.demo.dto.AuthRequest;
import com.vijay.demo.dto.BookDTO;
import com.vijay.demo.dto.LoginResponseDTO;
import com.vijay.demo.entity.Book;
import com.vijay.demo.service.BookService;
import com.vijay.demo.service.JwtService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("admin"));

        // Only owner can get his book by id, admins can get all books
        // If owner is null, anyone or maybe just admin? Assuming just admin if no
        // owner.
        // Assuming if book.getOwner() is null, default behavior (maybe accessible? or
        // just admin?)
        // Let's assume strict: Owner must match OR Admin.

        if (!isAdmin && book.getOwner() != null && !book.getOwner().getUsername().equals(currentUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: You are not the owner or admin.");
        }

        return ResponseEntity.ok(book);
    }

    @GetMapping("/findBooks")
    public ResponseEntity<List<Book>> findBooksByAuthor(@RequestParam String authorName) {
        return ResponseEntity.ok(bookService.findBooksByAuthor(authorName));
    }

    @PostMapping("/addBook")
    public ResponseEntity<Book> addBook(@RequestBody BookDTO bookDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(bookDTO));
    }

    @PutMapping("/updateBook/{id}")
    public ResponseEntity<?> updateBookById(@PathVariable Long id, @RequestBody BookDTO bookDTO) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("admin"));

        if (!isAdmin && book.getOwner() != null && !book.getOwner().getUsername().equals(currentUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: You cannot update this book.");
        }

        return ResponseEntity.ok(bookService.updateBook(id, bookDTO));
    }

    @PatchMapping("/updateBook/{id}")
    public ResponseEntity<?> patchBookById(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("admin"));

        if (!isAdmin && book.getOwner() != null && !book.getOwner().getUsername().equals(currentUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: You cannot update this book.");
        }

        return ResponseEntity.ok(bookService.patchBook(id, updates));
    }

    @DeleteMapping("/deleteBook/{id}")
    public ResponseEntity<?> deleteBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("admin"));

        if (!isAdmin && book.getOwner() != null && !book.getOwner().getUsername().equals(currentUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: You cannot delete this book.");
        }

        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/delete/{authorName}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteByAuthor(@PathVariable String authorName) {
        bookService.deleteBooksByAuthor(authorName);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/loginToken")
    public ResponseEntity<Object> generateToken(@RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String token = jwtService.generateToken(authRequest.getUsername());

            return ResponseEntity
                    .ok(new LoginResponseDTO(authRequest.getUsername(), "Bearer " + token));
        } catch (BadCredentialsException e) {
            // Return 401 Unauthorized if authentication fails.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Username and Password is incorrect");
        }
    }

}