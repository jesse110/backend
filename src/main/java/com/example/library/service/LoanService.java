package com.example.library.service;

import com.example.library.api.dto.BorrowRequest;
import com.example.library.api.dto.LoanResponse;
import com.example.library.domain.Loan;
import com.example.library.domain.LoanStatus;
import com.example.library.domain.MemberStatus;
import com.example.library.repo.BookRepository;
import com.example.library.repo.LoanRepository;
import com.example.library.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public LoanService(BookRepository bookRepository, MemberRepository memberRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> list() {
        return loanRepository.findAll().stream().map(LoanService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse get(Long id) {
        return toResponse(loanRepository.findById(id).orElseThrow(() -> new NotFoundException("loan not found: " + id)));
    }

    @Transactional
    public LoanResponse borrow(BorrowRequest req) {
        var member = memberRepository.findById(req.memberId())
                .orElseThrow(() -> new NotFoundException("member not found: " + req.memberId()));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BadRequestException("member is not active: " + member.getId());
        }

        var book = bookRepository.findByIdForUpdate(req.bookId())
                .orElseThrow(() -> new NotFoundException("book not found: " + req.bookId()));
        if (book.getAvailableCopies() <= 0) {
            throw new BadRequestException("no available copies for book: " + book.getId());
        }

        int days = (req.days() == null || req.days() <= 0) ? 14 : req.days();
        LocalDate loanDate = LocalDate.now();

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setLoanDate(loanDate);
        loan.setDueDate(loanDate.plusDays(days));
        loan.setStatus(LoanStatus.BORROWED);

        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new NotFoundException("loan not found: " + loanId));
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BadRequestException("loan already returned: " + loanId);
        }

        Long bookId = loan.getBook().getId();
        var book = bookRepository.findByIdForUpdate(bookId).orElseThrow(() -> new NotFoundException("book not found: " + bookId));
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
        }
        bookRepository.save(book);

        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());
        return toResponse(loanRepository.save(loan));
    }

    static LoanResponse toResponse(Loan l) {
        return new LoanResponse(
                l.getId(),
                l.getBook().getId(),
                l.getBook().getTitle(),
                l.getMember().getId(),
                l.getMember().getName(),
                l.getLoanDate(),
                l.getDueDate(),
                l.getReturnDate(),
                l.getStatus(),
                l.getCreatedAt(),
                l.getUpdatedAt()
        );
    }
}

