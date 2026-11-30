package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.TransactionNature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionNatureRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TransactionNatureRepository transactionNatureRepository;

    @Test
    @DisplayName("save persists transaction nature and generates auto-increment ID in MySQL")
    void save_ShouldPersistNatureAndGenerateId_WhenValid() {
        TransactionNature nature = TransactionNature.builder().transactionNatureName("Fixed").build();

        TransactionNature saved = transactionNatureRepository.save(nature);
        entityManager.flush();

        assertThat(saved.getTransactionNatureId()).isNotNull().isPositive();
        assertThat(saved.getTransactionNatureName()).isEqualTo("Fixed");
    }

    @Test
    @DisplayName("findById returns transaction nature when ID exists")
    void findById_ShouldReturnNature_WhenIdExists() {
        TransactionNature persisted = entityManager.persist(
                TransactionNature.builder().transactionNatureName("Variable").build());
        entityManager.flush();
        entityManager.clear();

        Optional<TransactionNature> found = transactionNatureRepository.findById(persisted.getTransactionNatureId());

        assertThat(found).isPresent();
        assertThat(found.get().getTransactionNatureName()).isEqualTo("Variable");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<TransactionNature> found = transactionNatureRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all transaction natures in MySQL")
    void findAll_ShouldReturnAllNatures() {
        entityManager.persist(TransactionNature.builder().transactionNatureName("Nature 1").build());
        entityManager.persist(TransactionNature.builder().transactionNatureName("Nature 2").build());
        entityManager.flush();
        entityManager.clear();

        List<TransactionNature> natures = transactionNatureRepository.findAll();

        assertThat(natures).hasSize(2);
        assertThat(natures).extracting(TransactionNature::getTransactionNatureName)
                .containsExactlyInAnyOrder("Nature 1", "Nature 2");
    }

    @Test
    @DisplayName("deleteById removes transaction nature from database")
    void deleteById_ShouldRemoveNature_WhenExists() {
        TransactionNature persisted = entityManager.persist(
                TransactionNature.builder().transactionNatureName("To Delete").build());
        entityManager.flush();
        entityManager.clear();

        transactionNatureRepository.deleteById(persisted.getTransactionNatureId());
        entityManager.flush();

        TransactionNature found = entityManager.find(TransactionNature.class, persisted.getTransactionNatureId());
        assertThat(found).isNull();
    }
}
