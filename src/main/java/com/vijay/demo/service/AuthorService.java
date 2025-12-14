package com.vijay.demo.service;

import com.vijay.demo.entity.Author;
import com.vijay.demo.repo.AuthorRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthorService {

    @Autowired
    private AuthorRepo authorRepo;

    public Author saveAuthor(Author author) {
        return authorRepo.save(author);
    }

    public List<Author> getAllAuthors() {
        return authorRepo.findAll();
    }

    public Author getAuthorById(Long id) {
        Optional<Author> author = authorRepo.findById(id);
        if (author.isPresent()) {
            return author.get();
        } else {
            return null;
        }
    }
}