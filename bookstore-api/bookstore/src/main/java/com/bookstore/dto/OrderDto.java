package com.bookstore.dto;

import com.bookstore.entity.enums.OrderStatus;
import com.bookstore.entity.enums.PaymentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Data
    public static class ItemRequest {
        @NotNull(message = "Book ID is required")
        private Long bookId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
    }

    @Data
    public static class CreateRequest {
        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        private List<ItemRequest> items;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull(message = "Status is required")
        private OrderStatus status;

        private PaymentStatus paymentStatus;
    }

    @Data
    public static class ItemResponse {
        private Long bookId;
        private String bookTitle;
        private String bookAuthors;
        private Integer quantity;
        private BigDecimal priceAtPurchase;
        private BigDecimal subtotal;
    }

    @Data
    public static class Response {
        private Long id;
        private Long userId;
        private String customerName;
        private String customerEmail;
        private List<ItemResponse> items;
        private BigDecimal totalAmount;
        private OrderStatus status;
        private PaymentStatus paymentStatus;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
