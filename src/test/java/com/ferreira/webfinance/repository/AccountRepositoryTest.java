package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.entity.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AccountRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @DisplayName("save persists account and generates auto-increment ID in MySQL")
    void save_ShouldPersistAccountAndGenerateId_WhenValid() {
        Account account = Account.builder().accountName("Checking Account").build();

        Account saved = accountRepository.save(account);
        entityManager.flush();

        assertThat(saved.getAccountId()).isNotNull().isPositive();
        assertThat(saved.getAccountName()).isEqualTo("Checking Account");
    }

    @Test
    @DisplayName("findById returns account when ID exists")
    void findById_ShouldReturnAccount_WhenIdExists() {
        Account persisted = entityManager.persist(Account.builder().accountName("Investment Account").build());
        entityManager.flush();
        entityManager.clear();

        Optional<Account> found = accountRepository.findById(persisted.getAccountId());

        assertThat(found).isPresent();
        assertThat(found.get().getAccountName()).isEqualTo("Investment Account");
    }

    @Test
    @DisplayName("findById returns empty optional when ID does not exist")
    void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<Account> found = accountRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all accounts in MySQL")
    void findAll_ShouldReturnAllAccounts() {
        entityManager.persist(Account.builder().accountName("Account 1").build());
        entityManager.persist(Account.builder().accountName("Account 2").build());
        entityManager.flush();
        entityManager.clear();

        List<Account> accounts = accountRepository.findAll();

        assertThat(accounts).hasSize(2);
        assertThat(accounts).extracting(Account::getAccountName)
                .containsExactlyInAnyOrder("Account 1", "Account 2");
    }

    @Test
    @DisplayName("deleteById removes account from database")
    void deleteById_ShouldRemoveAccount_WhenExists() {
        Account persisted = entityManager.persist(Account.builder().accountName("To Delete").build());
        entityManager.flush();
        entityManager.clear();

        accountRepository.deleteById(persisted.getAccountId());
        entityManager.flush();

        Account found = entityManager.find(Account.class, persisted.getAccountId());
        assertThat(found).isNull();
    }
}
