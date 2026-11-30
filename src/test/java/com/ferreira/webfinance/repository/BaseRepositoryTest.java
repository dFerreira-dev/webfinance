package com.ferreira.webfinance.repository;

import com.ferreira.webfinance.integration.config.AbstractTestcontainersMySQLTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public abstract class BaseRepositoryTest extends AbstractTestcontainersMySQLTest {

    @Autowired
    protected TestEntityManager entityManager;
}
