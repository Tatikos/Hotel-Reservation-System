package cy.ac.ucy.cs.epl425.HRS.init;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.model.Role;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import cy.ac.ucy.cs.epl425.HRS.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

  private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

  @Autowired private PersonRepository personRepository;

  @Autowired private RoleRepository roleRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  /**
   * Initializes the database with a set of default test users (guests and managers) automatically
   * upon application startup. Skips initialization if the persons table is already populated.
   */
  @PostConstruct
  public void seedUsers() {
    if (personRepository.count() > 0) {
      log.info("DataInitializer: persons table already populated, skipping seed.");
      return;
    }

    log.info("DataInitializer: seeding mandatory test users …");

    Role guest =
        roleRepository
            .findById(1)
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "Role GUEST (id=1) not found. Did you import hrs.sql?"));
    Role manager =
        roleRepository
            .findById(2)
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "Role MANAGER (id=2) not found. Did you import hrs.sql?"));

    List<Person> users =
        List.of(
            build("jsmith", "epl42$", guest, "John", "Smith", "London", LocalDate.of(2020, 3, 4)),
            build("dalves", "secure", manager, "Dany", "Alves", "Rome", LocalDate.of(2019, 9, 22)),
            build(
                "atrevor",
                "letmein",
                guest,
                "Andrew",
                "Trevor",
                "London",
                LocalDate.of(2021, 12, 11)),
            build(
                "mgarcia",
                "!234$",
                manager,
                "Mikel",
                "Garcia",
                "Geneva",
                LocalDate.of(2020, 8, 31)));

    personRepository.saveAll(users);
    log.info("DataInitializer: {} users created.", users.size());
  }

  /**
   * Constructs a new Person entity with the provided details, automatically encoding the raw
   * password before assignment.
   *
   * @param username The unique username for the person.
   * @param rawPassword The plain text password to be encoded and stored.
   * @param role The Role assigned to the person (e.g., GUEST or MANAGER).
   * @param firstname The person's first name.
   * @param lastname The person's last name.
   * @param city The person's city of residence.
   * @param dob The person's date of birth.
   * @return The fully constructed and populated Person object.
   */
  private Person build(
      String username,
      String rawPassword,
      Role role,
      String firstname,
      String lastname,
      String city,
      LocalDate dob) {
    Person p = new Person();
    p.setUsername(username);
    p.setPassword(passwordEncoder.encode(rawPassword));
    p.setRole(role);
    p.setFirstname(firstname);
    p.setLastname(lastname);
    p.setCity(city);
    p.setDateOfBirth(dob);
    return p;
  }
}
