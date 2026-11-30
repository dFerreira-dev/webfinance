package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    private Account account;
    private TransactionType expenseType;
    private TransactionNature debitNature;
    private TransactionCategory foodCategory;
    private PaymentMethod creditCard;

    @BeforeEach
    void setUp() {
        account = entityManager.persist(Account.builder().accountName("Checking Account").build());
        expenseType = entityManager.persist(TransactionType.builder().transactionTypeName("Expense").build());
        debitNature = entityManager.persist(TransactionNature.builder().transactionNatureName("Debit").build());
        foodCategory = entityManager.persist(TransactionCategory.builder().transactionCategoryName("Food").build());
        creditCard = entityManager.persist(PaymentMethod.builder().paymentMethodName("Credit Card").build());
        entityManager.flush();
    }

    private Transaction buildTransaction(BigDecimal amount, String description) {
        return Transaction.builder()
                .account(account)
                .transactionType(expenseType)
                .transactionNature(debitNature)
                .transactionCategory(foodCategory)
                .paymentMethod(creditCard)
                .amount(amount)
                .transactionDate(LocalDate.of(2026, 11, 10))
                .effectiveTransactionDate(LocalDate.of(2026, 11, 11))
                .description(description)
                .build();
    }

    @Test
    @DisplayName("save persists transaction, maps relationships and generates auto-increment ID in MySQL")
    void save_ShouldPersistTransactionAndGenerateId_WhenValid() {
        Transaction transaction = buildTransaction(new BigDecimal("125.75"), "Supermarket Grocery");

        Transaction saved = transactionRepository.save(transaction);
        entityManager.flush();

        assertThat(saved.getTransactionId()).isNotNull().isPositive();
        assertThat(saved.getAmount()).isEqualByComparingTo("125.75");
        assertThat(saved.getDescription()).isEqualTo("Supermarket Grocery");
        assertThat(saved.getAccount().getAccountId()).isEqualTo(account.getAccountId());
        assertThat(saved.getTransactionType().getTransactionTypeId()).isEqualTo(expenseType.getTransactionTypeId());
        assertThat(saved.getTransactionNature().getTransactionNatureId()).isEqualTo(debitNature.getTransactionNatureId());
        assertThat(saved.getTransactionCategory().getTransactionCategoryId()).isEqualTo(foodCategory.getTransactionCategoryId());
        assertThat(saved.getPaymentMethod().getPaymentMethodID()).isEqualTo(creditCard.getPaymentMethodID());
    }

    @Test
    @DisplayName("findById returns transaction when it exists")
    void findById_ShouldReturnTransaction_WhenIdExists() {
        Transaction persisted = entityManager.persist(buildTransaction(new BigDecimal("50.00"), "Coffee Shop"));
        entityManager.flush();
        entityManager.clear();

        Optional<Transaction> found = transactionRepository.findById(persisted.getTransactionId());

        assertThat(found).isPresent();
        assertThat(found.get().getDescription()).isEqualTo("Coffee Shop");
        assertThat(found.get().getAmount()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<Transaction> found = transactionRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all transactions persisted in MySQL")
    void findAll_ShouldReturnAllTransactions() {
        entityManager.persist(buildTransaction(new BigDecimal("20.00"), "Item 1"));
        entityManager.persist(buildTransaction(new BigDecimal("40.00"), "Item 2"));
        entityManager.flush();
        entityManager.clear();

        List<Transaction> transactions = transactionRepository.findAll();

        assertThat(transactions).hasSize(2);
        assertThat(transactions).extracting(Transaction::getDescription)
                .containsExactlyInAnyOrder("Item 1", "Item 2");
    }

    @Test
    @DisplayName("delete removes transaction from database")
    void delete_ShouldRemoveTransaction_WhenExists() {
        Transaction persisted = entityManager.persist(buildTransaction(new BigDecimal("99.90"), "To Delete"));
        entityManager.flush();
        entityManager.clear();

        transactionRepository.deleteById(persisted.getTransactionId());
        entityManager.flush();

        Transaction foundAfterDelete = entityManager.find(Transaction.class, persisted.getTransactionId());
        assertThat(foundAfterDelete).isNull();
    }
}
