package com.javaentreprise.proxibanquesi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:proxibanque-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
class ProxiBanqueSiApplicationTests {
    @Autowired DataSource dataSource;

    @Test
    void connexionH2() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isValid(2));
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:"));
        }
    }

}
