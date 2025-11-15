package com.example.library.controller;

import com.example.library.model.Book;
import com.example.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    
    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody Book bookRequest) {
        Book savedBook = bookService.addNewBookOrAddStock(bookRequest);
        return new ResponseEntity<>(savedBook, HttpStatus.CREATED);
    }
    
    
    @GetMapping("/available")
    public ResponseEntity<List<Book>> getAvailableBooks() {
        List<Book> books = bookService.getAllAvailableBooks();
        return ResponseEntity.ok(books);
    }
    
    
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam String title) {
        List<Book> books = bookService.searchByTitle(title);
        return ResponseEntity.ok(books);
    }

    
    @PutMapping("/{isbn}/checkout")
    public ResponseEntity<?> checkoutBook(@PathVariable String isbn, 
                                          @RequestParam String userId) {
        try {
            Book updatedBook = bookService.checkoutBook(isbn, userId);
            return ResponseEntity.ok(updatedBook);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    
    @PutMapping("/{isbn}/return")
    public ResponseEntity<?> returnBook(@PathVariable String isbn,
                                        @RequestParam String userId) {
        try {
            Book updatedBook = bookService.returnBook(isbn, userId);
            return ResponseEntity.ok(updatedBook);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}