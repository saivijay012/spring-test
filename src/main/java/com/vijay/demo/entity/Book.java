package com.vijay.demo.entity;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

public class Book {
    private long id;
    private String title;
    private Author author;
    private User owner;
    private Set<Category> categories = new HashSet<>();
}