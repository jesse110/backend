package com.example.library.repo;

import com.example.library.domain.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findAllByUserIdIsNull();
    Optional<CartItem> findByUserIdIsNullAndBook_Id(Long bookId);
}

