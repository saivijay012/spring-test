package com.vijay.demo.entity;

import jakarta.persistence.*;
import java.util.List;

public class Author {
    private Long id;
    private String name;
    private String email;
    private List<Book> books;
}