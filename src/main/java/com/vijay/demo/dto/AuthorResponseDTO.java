package com.vijay.demo.dto;
import com.vijay.demo.entity.Author;
public class AuthorResponseDTO {
    private Long id;
    private String name;
    private String email;
    public static void fromEntity(Author author) {} 
}