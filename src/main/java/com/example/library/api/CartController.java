package com.example.library.api;

import com.example.library.api.dto.AddCartItemRequest;
import com.example.library.api.dto.CartItemResponse;
import com.example.library.api.dto.UpdateCartItemRequest;
import com.example.library.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartItemResponse> get() {
        return cartService.getCart();
    }

    @PostMapping("/items")
    public CartItemResponse add(@Valid @RequestBody AddCartItemRequest req) {
        return cartService.add(req);
    }

    @PatchMapping("/items/{id}")
    public CartItemResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest req) {
        return cartService.update(id, req);
    }

    @DeleteMapping("/items/{id}")
    public void remove(@PathVariable Long id) {
        cartService.remove(id);
    }
}

