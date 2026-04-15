package cy.ac.ucy.cs.epl425.HRS;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class HrsApplicationTests {

    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariaDBContainer = new MariaDBContainer<>("mariadb:10.11");


    /**
     * Verifies that the Spring application context loads successfully.
     * This test also ensures that the configured MariaDB Testcontainer starts up 
     * and connects properly before the application context initializes.
     */
    @Test
    void contextLoads() {
    }
}