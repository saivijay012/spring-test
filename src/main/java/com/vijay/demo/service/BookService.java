package com.vijay.demo.service;

import com.vijay.demo.dto.BookDTO;
import java.util.Map;

public class BookService {

    public void getAllBooks() {}
    public void getBookById(Long id) {}
    public void addBook(BookDTO bookDTO) {}
    public void updateBook(Long id, BookDTO bookDTO) {}
    public void deleteBook(Long id) {}
    public void findBooksByAuthor(String authorName) {}
    public void patchBook(Long id, Map<String, Object> updates) {}
    public void deleteBooksByAuthor(String authorName) {}
}