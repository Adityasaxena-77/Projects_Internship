package com.bookstore.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

public class BookDto {

    @Data
    public static class Request {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Author(s) is required")
        private String authors;

        @NotBlank(message = "Genre is required")
        private String genre;

        @NotBlank(message = "ISBN is required")
        private String isbn;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        private BigDecimal price;

        private String description;

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")
        private Integer stockQuantity;

        private String imageUrl;
    }

    @Data
    public static class Response {
        private Long id;
        private String title;
        private String authors;
        private String genre;
        private String isbn;
        private BigDecimal price;
        private String description;
        private Integer stockQuantity;
        private String imageUrl;
    }

    @Data
    public static class UpdateRequest {
        private String title;
        private String authors;
        private String genre;

        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        private BigDecimal price;

        private String description;

        @Min(value = 0, message = "Stock quantity cannot be negative")
        private Integer stockQuantity;

        private String imageUrl;
    }
}
