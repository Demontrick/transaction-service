package com.integer.transaction.service;

import com.integer.transaction.dto.TransactionRequest;
import com.integer.transaction.dto.TransactionResponse;
import com.integer.transaction.model.Transaction;
import com.integer.transaction.model.TransactionStatus;
import com.integer.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionResponse createTransaction(TransactionRequest request) {
        Transaction transaction = Transaction.builder()
                .accountId(request.getAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(TransactionStatus.PENDING)
                .build();

        Transaction saved = repository.save(transaction);
        return mapToResponse(saved);
    }

    public List<TransactionResponse> getByAccountId(String accountId) {
        return repository.findByAccountId(accountId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getByStatus(String status) {
        TransactionStatus ts = TransactionStatus.valueOf(status);
        return repository.findByStatus(ts)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TransactionResponse updateStatus(Long id, String status) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionStatus newStatus = TransactionStatus.valueOf(status);

        validateTransition(transaction.getStatus(), newStatus);

        transaction.setStatus(newStatus);
        return mapToResponse(repository.save(transaction));
    }

    private void validateTransition(TransactionStatus current, TransactionStatus next) {
        if (current == TransactionStatus.PENDING &&
                (next == TransactionStatus.COMPLETED || next == TransactionStatus.FAILED)) {
            return;
        }

        if (current == TransactionStatus.COMPLETED || current == TransactionStatus.FAILED) {
            throw new RuntimeException("No transitions allowed from final state: " + current);
        }

        throw new RuntimeException("Invalid status transition: " + current + " → " + next);
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .accountId(t.getAccountId())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .build();
    }
}