package com.vijay.demo.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookDTO {
    private String title;
    private Long authorId;
    private List<Long> categoryIds;
}