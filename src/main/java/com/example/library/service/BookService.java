package com.example.library.service;

import com.example.library.api.dto.BookResponse;
import com.example.library.api.dto.CreateBookRequest;
import com.example.library.api.dto.UpdateBookRequest;
import com.example.library.domain.Book;
import com.example.library.repo.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> list() {
        return bookRepository.findAll().stream().map(BookService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return toResponse(bookRepository.findById(id).orElseThrow(() -> new NotFoundException("book not found: " + id)));
    }

    @Transactional
    public BookResponse create(CreateBookRequest req) {
        bookRepository.findByIsbn(req.isbn()).ifPresent(b -> { throw new BadRequestException("isbn already exists: " + req.isbn()); });

        Book b = new Book();
        b.setIsbn(req.isbn());
        b.setTitle(req.title());
        b.setAuthor(req.author());
        b.setPublisher(req.publisher());
        b.setPublishDate(req.publishDate());
        b.setTotalCopies(req.totalCopies());
        b.setAvailableCopies(req.totalCopies());
        b.setPriceCents(req.priceCents());
        b.setStock(req.stock());
        b.setCoverImageUrl(req.coverImageUrl());
        return toResponse(bookRepository.save(b));
    }

    @Transactional
    public BookResponse update(Long id, UpdateBookRequest req) {
        Book b = bookRepository.findById(id).orElseThrow(() -> new NotFoundException("book not found: " + id));
        int delta = req.totalCopies() - b.getTotalCopies();
        if (delta < 0) {
            int borrowed = b.getTotalCopies() - b.getAvailableCopies();
            if (req.totalCopies() < borrowed) {
                throw new BadRequestException("totalCopies cannot be less than borrowed copies (" + borrowed + ")");
            }
        }
        b.setTitle(req.title());
        b.setAuthor(req.author());
        b.setPublisher(req.publisher());
        b.setPublishDate(req.publishDate());
        b.setTotalCopies(req.totalCopies());
        b.setAvailableCopies(b.getAvailableCopies() + delta);
        b.setPriceCents(req.priceCents());
        b.setStock(req.stock());
        b.setCoverImageUrl(req.coverImageUrl());
        return toResponse(bookRepository.save(b));
    }

    @Transactional
    public void delete(Long id) {
        Book b = bookRepository.findById(id).orElseThrow(() -> new NotFoundException("book not found: " + id));
        int borrowed = b.getTotalCopies() - b.getAvailableCopies();
        if (borrowed > 0) {
            throw new BadRequestException("cannot delete book with active loans");
        }
        bookRepository.delete(b);
    }

    static BookResponse toResponse(Book b) {
        return new BookResponse(
                b.getId(),
                b.getIsbn(),
                b.getTitle(),
                b.getAuthor(),
                b.getPublisher(),
                b.getPublishDate(),
                b.getTotalCopies(),
                b.getAvailableCopies(),
                b.getPriceCents(),
                b.getStock(),
                b.getCoverImageUrl(),
                b.getCreatedAt(),
                b.getUpdatedAt()
        );
    }
}

