package com.integer.transaction.service;

import com.integer.transaction.dto.TransactionRequest;
import com.integer.transaction.dto.TransactionResponse;
import com.integer.transaction.model.Transaction;
import com.integer.transaction.model.TransactionStatus;
import com.integer.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction mockTransaction;

    @BeforeEach
    void setUp() {
        mockTransaction = Transaction.builder()
                .id(1L)
                .accountId("ACC-001")
                .amount(new BigDecimal("5000.00"))
                .currency("EUR")
                .status(TransactionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTransaction_shouldReturnResponse() {
        TransactionRequest request = new TransactionRequest(
                "ACC-001", new BigDecimal("5000.00"), "EUR");

        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(mockTransaction);

        TransactionResponse response = transactionService
                .createTransaction(request);

        assertNotNull(response);
        assertEquals("ACC-001", response.getAccountId());
        assertEquals(TransactionStatus.PENDING, response.getStatus());
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void getByAccountId_shouldReturnList() {
        when(transactionRepository.findByAccountId("ACC-001"))
                .thenReturn(List.of(mockTransaction));

        List<TransactionResponse> result = transactionService
                .getByAccountId("ACC-001");

        assertEquals(1, result.size());
        assertEquals("ACC-001", result.get(0).getAccountId());
    }

    @Test
    void updateStatus_validTransition_shouldUpdate() {
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));
        when(transactionRepository.save(any()))
                .thenReturn(mockTransaction);

        assertDoesNotThrow(() ->
                transactionService.updateStatus(1L, "COMPLETED"));
        verify(transactionRepository).save(any());
    }

    @Test
    void updateStatus_invalidTransition_shouldThrow() {
        mockTransaction.setStatus(TransactionStatus.FAILED);

        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));

        assertThrows(RuntimeException.class, () ->
                transactionService.updateStatus(1L, "COMPLETED"));
    }

    @Test
    void getByStatus_shouldReturnFilteredList() {
        when(transactionRepository.findByStatus(TransactionStatus.PENDING))
                .thenReturn(List.of(mockTransaction));

        List<TransactionResponse> result = transactionService
                .getByStatus("PENDING");

        assertEquals(1, result.size());
        assertEquals(TransactionStatus.PENDING, result.get(0).getStatus());
    }
}