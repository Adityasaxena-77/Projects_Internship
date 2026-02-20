package com.bookstore;

import com.bookstore.dto.BookDto;
import com.bookstore.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    private BookDto.Response buildBookResponse() {
        BookDto.Response response = new BookDto.Response();
        response.setId(1L);
        response.setTitle("Clean Code");
        response.setAuthors("Robert C. Martin");
        response.setGenre("Programming");
        response.setIsbn("978-0132350884");
        response.setPrice(new BigDecimal("35.99"));
        response.setStockQuantity(10);
        return response;
    }

    @Test
    void getBooks_ShouldReturnOk_WhenPublicAccess() throws Exception {
        BookDto.Response book = buildBookResponse();
        Page<BookDto.Response> page = new PageImpl<>(List.of(book));
        when(bookService.getAllBooks(anyInt(), anyInt(), anyString(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Clean Code"));
    }

    @Test
    void getBookById_ShouldReturnBook() throws Exception {
        BookDto.Response book = buildBookResponse();
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Clean Code"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBook_ShouldReturnCreated_WhenAdmin() throws Exception {
        BookDto.Request request = new BookDto.Request();
        request.setTitle("Clean Code");
        request.setAuthors("Robert C. Martin");
        request.setGenre("Programming");
        request.setIsbn("978-0132350884");
        request.setPrice(new BigDecimal("35.99"));
        request.setStockQuantity(10);

        BookDto.Response response = buildBookResponse();
        when(bookService.createBook(any(BookDto.Request.class))).thenReturn(response);

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createBook_ShouldReturn403_WhenCustomer() throws Exception {
        BookDto.Request request = new BookDto.Request();
        request.setTitle("Some Book");
        request.setAuthors("Author");
        request.setGenre("Fiction");
        request.setIsbn("123-456");
        request.setPrice(new BigDecimal("10.00"));
        request.setStockQuantity(5);

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBook_ShouldReturn403_WhenUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
    }
}
