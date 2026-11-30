package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.TransactionCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionCategoryRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TransactionCategoryRepository transactionCategoryRepository;

    @Test
    @DisplayName("save persists transaction category and generates auto-increment ID in MySQL")
    void save_ShouldPersistCategoryAndGenerateId_WhenValid() {
        TransactionCategory category = TransactionCategory.builder().transactionCategoryName("Salary").build();

        TransactionCategory saved = transactionCategoryRepository.save(category);
        entityManager.flush();

        assertThat(saved.getTransactionCategoryId()).isNotNull().isPositive();
        assertThat(saved.getTransactionCategoryName()).isEqualTo("Salary");
    }

    @Test
    @DisplayName("findById returns transaction category when ID exists")
    void findById_ShouldReturnCategory_WhenIdExists() {
        TransactionCategory persisted = entityManager.persist(
                TransactionCategory.builder().transactionCategoryName("Groceries").build());
        entityManager.flush();
        entityManager.clear();

        Optional<TransactionCategory> found = transactionCategoryRepository.findById(persisted.getTransactionCategoryId());

        assertThat(found).isPresent();
        assertThat(found.get().getTransactionCategoryName()).isEqualTo("Groceries");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<TransactionCategory> found = transactionCategoryRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all transaction categories in MySQL")
    void findAll_ShouldReturnAllCategories() {
        entityManager.persist(TransactionCategory.builder().transactionCategoryName("Category 1").build());
        entityManager.persist(TransactionCategory.builder().transactionCategoryName("Category 2").build());
        entityManager.flush();
        entityManager.clear();

        List<TransactionCategory> categories = transactionCategoryRepository.findAll();

        assertThat(categories).hasSize(2);
        assertThat(categories).extracting(TransactionCategory::getTransactionCategoryName)
                .containsExactlyInAnyOrder("Category 1", "Category 2");
    }

    @Test
    @DisplayName("deleteById removes transaction category from database")
    void deleteById_ShouldRemoveCategory_WhenExists() {
        TransactionCategory persisted = entityManager.persist(
                TransactionCategory.builder().transactionCategoryName("To Delete").build());
        entityManager.flush();
        entityManager.clear();

        transactionCategoryRepository.deleteById(persisted.getTransactionCategoryId());
        entityManager.flush();

        TransactionCategory found = entityManager.find(TransactionCategory.class, persisted.getTransactionCategoryId());
        assertThat(found).isNull();
    }
}
