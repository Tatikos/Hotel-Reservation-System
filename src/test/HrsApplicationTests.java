package cy.ac.ucy.cs.epl425.HRS;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.datasource.url=jdbc:mysql://localhost:3306/hrs?useSSL=false&serverTimezone=UTC"
})
class HrsApplicationTests {

    @Test
    void contextLoads() {
    }
}
