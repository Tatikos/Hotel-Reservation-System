package cy.ac.ucy.cs.epl425.HRS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HrsApplication {

  /**
   * The main entry point for the HRS Spring Boot application. It bootstraps the application
   * context, initializes the Spring environment, and starts the embedded web server.
   *
   * @param args Command-line arguments passed to the application during startup.
   */
  public static void main(String[] args) {
    SpringApplication.run(HrsApplication.class, args);
  }
}
