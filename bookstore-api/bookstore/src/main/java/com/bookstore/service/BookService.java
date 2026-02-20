package com.bookstore.service;

import com.bookstore.dto.BookDto;
import com.bookstore.entity.Book;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public Page<BookDto.Response> getAllBooks(int page, int size, String sortBy, String search, String genre) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<Book> books;

        if (search != null && !search.isBlank() || genre != null && !genre.isBlank()) {
            books = bookRepository.findWithFilters(
                    search != null && !search.isBlank() ? search : null,
                    genre != null && !genre.isBlank() ? genre : null,
                    pageable);
        } else {
            books = bookRepository.findAll(pageable);
        }

        return books.map(this::toResponse);
    }

    public BookDto.Response getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
        return toResponse(book);
    }

    @Transactional
    public BookDto.Response createBook(BookDto.Request request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BadRequestException("A book with ISBN " + request.getIsbn() + " already exists");
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .authors(request.getAuthors())
                .genre(request.getGenre())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .description(request.getDescription())
                .stockQuantity(request.getStockQuantity())
                .imageUrl(request.getImageUrl())
                .build();

        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookDto.Response updateBook(Long id, BookDto.UpdateRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));

        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getAuthors() != null) book.setAuthors(request.getAuthors());
        if (request.getGenre() != null) book.setGenre(request.getGenre());
        if (request.getPrice() != null) book.setPrice(request.getPrice());
        if (request.getDescription() != null) book.setDescription(request.getDescription());
        if (request.getStockQuantity() != null) book.setStockQuantity(request.getStockQuantity());
        if (request.getImageUrl() != null) book.setImageUrl(request.getImageUrl());

        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book", id);
        }
        bookRepository.deleteById(id);
    }

    public BookDto.Response toResponse(Book book) {
        BookDto.Response response = new BookDto.Response();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setAuthors(book.getAuthors());
        response.setGenre(book.getGenre());
        response.setIsbn(book.getIsbn());
        response.setPrice(book.getPrice());
        response.setDescription(book.getDescription());
        response.setStockQuantity(book.getStockQuantity());
        response.setImageUrl(book.getImageUrl());
        return response;
    }

    // Internal method for order processing
    public Book findBookEntityById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    @Transactional
    public void saveBook(Book book) {
        bookRepository.save(book);
    }
}
