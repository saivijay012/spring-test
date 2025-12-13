package com.vijay.demo.entity;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

public class Category {
    private Long id;
    private String name;
    private Set<Book> books = new HashSet<>();
}