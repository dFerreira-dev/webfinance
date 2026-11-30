package com.ferreira.webfinance.integration.config;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@ActiveProfiles("test")
public abstract class AbstractTestcontainersMySQLTest {

    @ServiceConnection
    protected static final MySQLContainer mysqlContainer = new MySQLContainer(DockerImageName.parse("mysql:8.4"))
            .withDatabaseName("webfinance")
            .withUsername("webfinance")
            .withPassword("webfinance")
            .withReuse(true);

    static {
        mysqlContainer.start();
    }
}
