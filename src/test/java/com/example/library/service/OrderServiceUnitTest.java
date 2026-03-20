package com.example.library.service;

import com.example.library.api.dto.OrderResponse;
import com.example.library.domain.Book;
import com.example.library.domain.CartItem;
import com.example.library.domain.Order;
import com.example.library.domain.OrderItem;
import com.example.library.domain.OrderStatus;
import com.example.library.repo.BookRepository;
import com.example.library.repo.CartItemRepository;
import com.example.library.repo.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceUnitTest {

    @Test
    void createFromCart_emptyCart_throwsBadRequest() {
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);

        when(cartItemRepository.findAllByUserIdIsNull()).thenReturn(List.of());

        OrderService service = new OrderService(orderRepository, cartItemRepository, bookRepository);

        assertThatThrownBy(service::createFromCart)
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cart is empty");
    }

    @Test
    void createFromCart_reducesBookStock_andCreatesOrder() {
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);

        Book book = new Book();
        book.setTitle("Effective Java");
        book.setPriceCents(500L);
        book.setStock(10);
        book.setAvailableCopies(10);

        CartItem ci = new CartItem();
        ci.setBook(book);
        ci.setQuantity(2);

        when(cartItemRepository.findAllByUserIdIsNull()).thenReturn(List.of(ci));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderService service = new OrderService(orderRepository, cartItemRepository, bookRepository);
        OrderResponse resp = service.createFromCart();

        assertThat(resp.status()).isEqualTo(OrderStatus.PENDING_PAYMENT.name());
        assertThat(resp.totalCents()).isEqualTo(500L * 2);
        assertThat(resp.items()).hasSize(1);
        assertThat(resp.items().get(0).quantity()).isEqualTo(2);
        assertThat(resp.items().get(0).unitPriceCents()).isEqualTo(500L);

        verify(cartItemRepository).deleteAll(anyList());

        // Ensure stock is reduced
        var bookCaptor = org.mockito.ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(bookCaptor.capture());
        assertThat(bookCaptor.getValue().getStock()).isEqualTo(8);
        assertThat(bookCaptor.getValue().getAvailableCopies()).isEqualTo(8);

        verify(orderRepository).save(any(Order.class));
    }
}

