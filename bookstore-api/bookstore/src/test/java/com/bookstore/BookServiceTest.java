package com.bookstore;

import com.bookstore.dto.BookDto;
import com.bookstore.entity.Book;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book testBook;
    private BookDto.Request bookRequest;

    @BeforeEach
    void setUp() {
        testBook = Book.builder()
                .id(1L)
                .title("Clean Code")
                .authors("Robert C. Martin")
                .genre("Programming")
                .isbn("978-0132350884")
                .price(new BigDecimal("35.99"))
                .stockQuantity(10)
                .description("A handbook of agile software craftsmanship")
                .build();

        bookRequest = new BookDto.Request();
        bookRequest.setTitle("Clean Code");
        bookRequest.setAuthors("Robert C. Martin");
        bookRequest.setGenre("Programming");
        bookRequest.setIsbn("978-0132350884");
        bookRequest.setPrice(new BigDecimal("35.99"));
        bookRequest.setStockQuantity(10);
    }

    @Test
    void getBookById_ShouldReturnBook_WhenBookExists() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        BookDto.Response result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle());
        assertEquals("Robert C. Martin", result.getAuthors());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_ShouldThrowException_WhenBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(99L));
    }

    @Test
    void createBook_ShouldCreateAndReturnBook_WhenValidRequest() {
        when(bookRepository.existsByIsbn(anyString())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        BookDto.Response result = bookService.createBook(bookRequest);

        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void createBook_ShouldThrowException_WhenIsbnAlreadyExists() {
        when(bookRepository.existsByIsbn(anyString())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> bookService.createBook(bookRequest));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_ShouldDeleteBook_WhenBookExists() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);

        assertDoesNotThrow(() -> bookService.deleteBook(1L));
        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBook_ShouldThrowException_WhenBookNotFound() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteBook(99L));
    }

    @Test
    void getAllBooks_ShouldReturnPagedResults() {
        Page<Book> bookPage = new PageImpl<>(List.of(testBook));
        when(bookRepository.findAll(any(Pageable.class))).thenReturn(bookPage);

        Page<BookDto.Response> result = bookService.getAllBooks(0, 10, "title", null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
