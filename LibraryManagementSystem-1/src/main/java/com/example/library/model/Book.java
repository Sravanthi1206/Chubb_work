package com.example.library.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "books")
@Data
public class Book {

    @Id
    private String id; 

    @Indexed(unique = true) // Enforce unique ISBNs
    private String isbn;

    private String title;
    private String author;
    private String category;

    // Inventory Fields
    private int totalQuantity;
    private int availableQuantity;

    // Tracks who has the borrowed copies
    private List<String> borrowers = new ArrayList<>();
}