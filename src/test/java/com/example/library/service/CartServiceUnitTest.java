package com.example.library.service;

import com.example.library.api.dto.AddCartItemRequest;
import com.example.library.api.dto.CartItemResponse;
import com.example.library.api.dto.UpdateCartItemRequest;
import com.example.library.domain.Book;
import com.example.library.domain.CartItem;
import com.example.library.repo.BookRepository;
import com.example.library.repo.CartItemRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CartServiceUnitTest {

    @Test
    void add_whenCartItemAbsent_createsNewItem_andIncreasesQuantity() {
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);

        Book book = new Book();
        book.setTitle("Clean Code");
        book.setPriceCents(1234L);
        book.setStock(10);
        book.setAvailableCopies(10);
        book.setCoverImageUrl("http://example/cover.png");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByUserIdIsNullAndBook_Id(1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));

        CartService service = new CartService(cartItemRepository, bookRepository);
        CartItemResponse resp = service.add(new AddCartItemRequest(1L, 2));

        assertThat(resp.title()).isEqualTo("Clean Code");
        assertThat(resp.priceCents()).isEqualTo(1234L);
        assertThat(resp.quantity()).isEqualTo(2);
        assertThat(resp.stock()).isEqualTo(10);

        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void add_throwsBadRequest_whenNotEnoughStock() {
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);

        Book book = new Book();
        book.setTitle("Clean Code");
        book.setPriceCents(1234L);
        book.setStock(1);
        book.setAvailableCopies(1);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByUserIdIsNullAndBook_Id(1L)).thenReturn(Optional.empty());

        CartService service = new CartService(cartItemRepository, bookRepository);

        assertThatThrownBy(() -> service.add(new AddCartItemRequest(1L, 2)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not enough stock");
    }

    @Test
    void update_throwsBadRequest_whenQuantityExceedsStock() {
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);

        Book book = new Book();
        book.setStock(1);
        book.setAvailableCopies(1);

        CartItem item = new CartItem();
        item.setBook(book);
        item.setQuantity(1);

        when(cartItemRepository.findById(99L)).thenReturn(Optional.of(item));

        CartService service = new CartService(cartItemRepository, bookRepository);

        assertThatThrownBy(() -> service.update(99L, new UpdateCartItemRequest(2)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not enough stock");
    }
}

