package com.vijay.demo.dto;
import com.vijay.demo.entity.Book;
import java.util.List;
public class BookResponseDTO {
    private Long id;
    private String title;
    private String authorName;
    private List<String> categories;
    private String ownerName;
    public static void fromEntity(Book book) {

    }
}