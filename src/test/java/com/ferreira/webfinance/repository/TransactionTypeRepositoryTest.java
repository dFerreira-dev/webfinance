package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.TransactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionTypeRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TransactionTypeRepository transactionTypeRepository;

    @Test
    @DisplayName("save persists transaction type and generates auto-increment ID in MySQL")
    void save_ShouldPersistTypeAndGenerateId_WhenValid() {
        TransactionType type = TransactionType.builder().transactionTypeName("Inflow").build();

        TransactionType saved = transactionTypeRepository.save(type);
        entityManager.flush();

        assertThat(saved.getTransactionTypeId()).isNotNull().isPositive();
        assertThat(saved.getTransactionTypeName()).isEqualTo("Inflow");
    }

    @Test
    @DisplayName("findById returns transaction type when ID exists")
    void findById_ShouldReturnType_WhenIdExists() {
        TransactionType persisted = entityManager.persist(
                TransactionType.builder().transactionTypeName("Outflow").build());
        entityManager.flush();
        entityManager.clear();

        Optional<TransactionType> found = transactionTypeRepository.findById(persisted.getTransactionTypeId());

        assertThat(found).isPresent();
        assertThat(found.get().getTransactionTypeName()).isEqualTo("Outflow");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<TransactionType> found = transactionTypeRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all transaction types in MySQL")
    void findAll_ShouldReturnAllTypes() {
        entityManager.persist(TransactionType.builder().transactionTypeName("Type 1").build());
        entityManager.persist(TransactionType.builder().transactionTypeName("Type 2").build());
        entityManager.flush();
        entityManager.clear();

        List<TransactionType> types = transactionTypeRepository.findAll();

        assertThat(types).hasSize(2);
        assertThat(types).extracting(TransactionType::getTransactionTypeName)
                .containsExactlyInAnyOrder("Type 1", "Type 2");
    }

    @Test
    @DisplayName("deleteById removes transaction type from database")
    void deleteById_ShouldRemoveType_WhenExists() {
        TransactionType persisted = entityManager.persist(
                TransactionType.builder().transactionTypeName("To Delete").build());
        entityManager.flush();
        entityManager.clear();

        transactionTypeRepository.deleteById(persisted.getTransactionTypeId());
        entityManager.flush();

        TransactionType found = entityManager.find(TransactionType.class, persisted.getTransactionTypeId());
        assertThat(found).isNull();
    }
}
