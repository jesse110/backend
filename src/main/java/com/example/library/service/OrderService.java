package com.example.library.service;

import com.example.library.api.dto.OrderItemResponse;
import com.example.library.api.dto.OrderResponse;
import com.example.library.domain.Order;
import com.example.library.domain.OrderItem;
import com.example.library.domain.OrderStatus;
import com.example.library.repo.BookRepository;
import com.example.library.repo.CartItemRepository;
import com.example.library.repo.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public OrderResponse createFromCart() {
        var cartItems = cartItemRepository.findAllByUserIdIsNull();
        if (cartItems.isEmpty()) {
            throw new BadRequestException("cart is empty");
        }

        Order o = new Order();
        o.setStatus(OrderStatus.PENDING_PAYMENT);

        long total = 0L;
        for (var ci : cartItems) {
            var b = ci.getBook();
            int qty = ci.getQuantity();
            if (b.getStock() < qty) {
                throw new BadRequestException("not enough stock for book: " + b.getId());
            }
            b.setStock(b.getStock() - qty);
            b.setAvailableCopies(Math.max(0, b.getAvailableCopies() - qty));
            bookRepository.save(b);

            OrderItem oi = new OrderItem();
            oi.setOrder(o);
            oi.setBook(b);
            oi.setUnitPriceCents(b.getPriceCents());
            oi.setQuantity(qty);
            o.getItems().add(oi);
            total += b.getPriceCents() * qty;
        }

        o.setTotalCents(total);
        Order saved = orderRepository.save(o);

        cartItemRepository.deleteAll(cartItems);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list() {
        return orderRepository.findAll().stream()
                .sorted(Comparator.comparing(Order::getId).reversed())
                .map(OrderService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return toResponse(orderRepository.findById(id).orElseThrow(() -> new NotFoundException("order not found: " + id)));
    }

    static OrderResponse toResponse(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getStatus().name(),
                o.getTotalCents(),
                o.getItems().stream().map(oi -> new OrderItemResponse(
                        oi.getId(),
                        oi.getBook().getId(),
                        oi.getBook().getTitle(),
                        oi.getUnitPriceCents(),
                        oi.getQuantity(),
                        oi.getBook().getCoverImageUrl()
                )).toList(),
                o.getCreatedAt(),
                o.getUpdatedAt()
        );
    }
}

