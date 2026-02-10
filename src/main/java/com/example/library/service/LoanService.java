package com.example.library.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    public Loan findById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + id));
    }

    public Loan save(Loan loan) {
        if (loan.getBook() != null && loan.getBook().getId() != null) {
            Book book = bookRepository.findById(loan.getBook().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Book not found with id: " + loan.getBook().getId()));
            loan.setBook(book);
        }
        return loanRepository.save(loan);
    }

    public void deleteById(Long id) {
        if (!loanRepository.existsById(id)) {
            throw new ResourceNotFoundException("Loan not found with id: " + id);
        }
        loanRepository.deleteById(id);
    }

    public List<Loan> findByBorrowerEmail(String email) {
        return loanRepository.findByBorrowerEmail(email);
    }

    public List<Loan> findActiveLoans() {
        return loanRepository.findByReturnDateIsNull();
    }
}
