package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.PaymentMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentMethodRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Test
    @DisplayName("save persists payment method and generates auto-increment ID in MySQL")
    void save_ShouldPersistPaymentMethodAndGenerateId_WhenValid() {
        PaymentMethod paymentMethod = PaymentMethod.builder().paymentMethodName("Credit Card").build();

        PaymentMethod saved = paymentMethodRepository.save(paymentMethod);
        entityManager.flush();

        assertThat(saved.getPaymentMethodID()).isNotNull().isPositive();
        assertThat(saved.getPaymentMethodName()).isEqualTo("Credit Card");
    }

    @Test
    @DisplayName("findById returns payment method when ID exists")
    void findById_ShouldReturnPaymentMethod_WhenIdExists() {
        PaymentMethod persisted = entityManager.persist(PaymentMethod.builder().paymentMethodName("Pix").build());
        entityManager.flush();
        entityManager.clear();

        Optional<PaymentMethod> found = paymentMethodRepository.findById(persisted.getPaymentMethodID());

        assertThat(found).isPresent();
        assertThat(found.get().getPaymentMethodName()).isEqualTo("Pix");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<PaymentMethod> found = paymentMethodRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all payment methods in MySQL")
    void findAll_ShouldReturnAllPaymentMethods() {
        entityManager.persist(PaymentMethod.builder().paymentMethodName("Debit Card").build());
        entityManager.persist(PaymentMethod.builder().paymentMethodName("Bank Slip").build());
        entityManager.flush();
        entityManager.clear();

        List<PaymentMethod> methods = paymentMethodRepository.findAll();

        assertThat(methods).hasSize(2);
        assertThat(methods).extracting(PaymentMethod::getPaymentMethodName)
                .containsExactlyInAnyOrder("Debit Card", "Bank Slip");
    }

    @Test
    @DisplayName("deleteById removes payment method from database")
    void deleteById_ShouldRemovePaymentMethod_WhenExists() {
        PaymentMethod persisted = entityManager.persist(PaymentMethod.builder().paymentMethodName("To Delete").build());
        entityManager.flush();
        entityManager.clear();

        paymentMethodRepository.deleteById(persisted.getPaymentMethodID());
        entityManager.flush();

        PaymentMethod found = entityManager.find(PaymentMethod.class, persisted.getPaymentMethodID());
        assertThat(found).isNull();
    }
}
