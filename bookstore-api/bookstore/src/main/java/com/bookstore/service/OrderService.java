package com.bookstore.service;

import com.bookstore.dto.OrderDto;
import com.bookstore.entity.Book;
import com.bookstore.entity.Order;
import com.bookstore.entity.OrderItem;
import com.bookstore.entity.User;
import com.bookstore.entity.enums.OrderStatus;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookService bookService;

    public Page<OrderDto.Response> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<OrderDto.Response> getOrdersByUser(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.findByUserId(user.getId(), pageable).map(this::toResponse);
    }

    public OrderDto.Response getOrderById(Long id, String userEmail, boolean isAdmin) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        if (!isAdmin && !order.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("You are not authorized to view this order");
        }

        return toResponse(order);
    }

    @Transactional
    public OrderDto.Response createOrder(OrderDto.CreateRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .totalAmount(BigDecimal.ZERO)
                .build();

        for (OrderDto.ItemRequest itemRequest : request.getItems()) {
            Book book = bookService.findBookEntityById(itemRequest.getBookId());

            if (book.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(book.getTitle(), book.getStockQuantity(), itemRequest.getQuantity());
            }

            // Deduct stock
            book.setStockQuantity(book.getStockQuantity() - itemRequest.getQuantity());
            bookService.saveBook(book);

            BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(itemRequest.getQuantity())
                    .priceAtPurchase(book.getPrice())
                    .build();

            orderItems.add(item);
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderDto.Response updateOrderStatus(Long id, OrderDto.UpdateStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        order.setStatus(request.getStatus());
        if (request.getPaymentStatus() != null) {
            order.setPaymentStatus(request.getPaymentStatus());
        }

        return toResponse(orderRepository.save(order));
    }

    private OrderDto.Response toResponse(Order order) {
        OrderDto.Response response = new OrderDto.Response();
        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setCustomerName(order.getUser().getName());
        response.setCustomerEmail(order.getUser().getEmail());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        List<OrderDto.ItemResponse> itemResponses = order.getOrderItems().stream().map(item -> {
            OrderDto.ItemResponse ir = new OrderDto.ItemResponse();
            ir.setBookId(item.getBook().getId());
            ir.setBookTitle(item.getBook().getTitle());
            ir.setBookAuthors(item.getBook().getAuthors());
            ir.setQuantity(item.getQuantity());
            ir.setPriceAtPurchase(item.getPriceAtPurchase());
            ir.setSubtotal(item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())));
            return ir;
        }).toList();

        response.setItems(itemResponses);
        return response;
    }
}
