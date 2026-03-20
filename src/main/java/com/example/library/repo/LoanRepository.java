package com.example.library.repo;

import com.example.library.domain.Loan;
import com.example.library.domain.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberIdAndStatus(Long memberId, LoanStatus status);
    List<Loan> findByBookIdAndStatus(Long bookId, LoanStatus status);
}

