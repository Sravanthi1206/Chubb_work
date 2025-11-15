package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    /**
     * Adds a new book title or adds stock to an existing one based on ISBN.
     */
    public Book addNewBookOrAddStock(Book bookRequest) {
        Optional<Book> existingBookOpt = bookRepository.findByIsbn(bookRequest.getIsbn());
        int quantityToAdd = bookRequest.getTotalQuantity();

        if (existingBookOpt.isPresent()) {
            // Book exists, just add stock
            Book book = existingBookOpt.get();
            book.setTotalQuantity(book.getTotalQuantity() + quantityToAdd);
            book.setAvailableQuantity(book.getAvailableQuantity() + quantityToAdd);
            
            System.out.println("SERVICE: Added " + quantityToAdd + " copies to " + book.getTitle());
            return bookRepository.save(book);

        } else {
            // New book title
            bookRequest.setAvailableQuantity(bookRequest.getTotalQuantity());
            bookRequest.setBorrowers(new ArrayList<>()); 
            
            System.out.println("SERVICE: Added new title: " + bookRequest.getTitle());
            return bookRepository.save(bookRequest);
        }
    }

    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Book> getAllAvailableBooks() {
        return bookRepository.findByAvailableQuantityGreaterThan(0);
    }

    public Book checkoutBook(String isbn, String userId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("Book with ISBN " + isbn + " not found."));

        if (book.getAvailableQuantity() > 0) {
            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            book.getBorrowers().add(userId);
            
            System.out.println("SERVICE: User " + userId + " checked out " + book.getTitle());
            return bookRepository.save(book);
        } else {
            System.err.println("ERROR: All copies of " + book.getTitle() + " are checked out.");
            throw new RuntimeException("All copies of this book are currently checked out.");
        }
    }

    public Book returnBook(String isbn, String userId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("Book with ISBN " + isbn + " not found."));

        if (book.getBorrowers().contains(userId)) {
            book.setAvailableQuantity(book.getAvailableQuantity() + 1);
            book.getBorrowers().remove(userId);
            
            System.out.println("SERVICE: User " + userId + " returned " + book.getTitle());
            return bookRepository.save(book);
        } else {
            System.err.println("ERROR: User " + userId + " did not borrow this book.");
            throw new RuntimeException("User " + userId + " did not borrow this book.");
        }
    }
}