package com.example.library.service;

import com.example.library.api.dto.AddCartItemRequest;
import com.example.library.api.dto.CartItemResponse;
import com.example.library.api.dto.UpdateCartItemRequest;
import com.example.library.domain.Book;
import com.example.library.domain.CartItem;
import com.example.library.repo.BookRepository;
import com.example.library.repo.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public CartService(CartItemRepository cartItemRepository, BookRepository bookRepository) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<CartItemResponse> getCart() {
        return cartItemRepository.findAllByUserIdIsNull().stream().map(CartService::toResponse).toList();
    }

    @Transactional
    public CartItemResponse add(AddCartItemRequest req) {
        Book b = bookRepository.findById(req.bookId()).orElseThrow(() -> new NotFoundException("book not found: " + req.bookId()));
        if (b.getStock() < req.quantity()) {
            throw new BadRequestException("not enough stock");
        }

        CartItem item = cartItemRepository.findByUserIdIsNullAndBook_Id(req.bookId())
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setBook(b);
                    ci.setQuantity(0);
                    return ci;
                });

        int nextQty = item.getQuantity() + req.quantity();
        if (b.getStock() < nextQty) {
            throw new BadRequestException("not enough stock");
        }
        item.setQuantity(nextQty);
        return toResponse(cartItemRepository.save(item));
    }

    @Transactional
    public CartItemResponse update(Long id, UpdateCartItemRequest req) {
        CartItem item = cartItemRepository.findById(id).orElseThrow(() -> new NotFoundException("cart item not found: " + id));
        Book b = item.getBook();
        if (b.getStock() < req.quantity()) {
            throw new BadRequestException("not enough stock");
        }
        item.setQuantity(req.quantity());
        return toResponse(cartItemRepository.save(item));
    }

    @Transactional
    public void remove(Long id) {
        CartItem item = cartItemRepository.findById(id).orElseThrow(() -> new NotFoundException("cart item not found: " + id));
        cartItemRepository.delete(item);
    }

    @Transactional
    public void clear() {
        cartItemRepository.deleteAll(cartItemRepository.findAllByUserIdIsNull());
    }

    static CartItemResponse toResponse(CartItem item) {
        var b = item.getBook();
        return new CartItemResponse(
                item.getId(),
                b.getId(),
                b.getTitle(),
                b.getPriceCents(),
                item.getQuantity(),
                b.getStock(),
                b.getCoverImageUrl(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}

