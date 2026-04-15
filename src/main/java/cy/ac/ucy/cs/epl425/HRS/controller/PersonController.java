package cy.ac.ucy.cs.epl425.HRS.controller;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.model.Role;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import cy.ac.ucy.cs.epl425.HRS.repository.RoleRepository;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

  private static final Logger log = LoggerFactory.getLogger(PersonController.class);

  @Autowired private PersonRepository personRepository;

  @Autowired private RoleRepository roleRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  /**
   * Checks if the currently authenticated user has the "ROLE_MANAGER" authority.
   *
   * @param auth The authentication object containing the user's granted authorities.
   * @return true if the user is a manager, false otherwise.
   */
  private boolean isManager(Authentication auth) {
    return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
  }

  /**
   * Retrieves the Person entity associated with the currently authenticated user based on their
   * username.
   *
   * @param auth The authentication object containing the current user's details.
   * @return An Optional containing the current Person if found, or an empty Optional otherwise.
   */
  private Optional<Person> currentPerson(Authentication auth) {
    return personRepository.findByUsername(auth.getName());
  }

  /**
   * Retrieves a list of all persons. If a city parameter is provided, it filters the results to
   * include only persons from that city (case-insensitive).
   *
   * @param city An optional string representing the city to filter by.
   * @return A ResponseEntity containing the list of persons and an HTTP 200 OK status, or HTTP 204
   *     No Content if the list is empty. Returns HTTP 500 on error.
   */
  @GetMapping
  public ResponseEntity<List<Person>> getAllPersons(@RequestParam(required = false) String city) {
    try {
      List<Person> persons =
          (city != null && !city.isBlank())
              ? personRepository.findByCityContainingIgnoreCase(city)
              : personRepository.findAll();

      return persons.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(persons);

    } catch (Exception e) {
      log.error("GET /api/persons failed", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Retrieves a specific person by their ID. Enforces authorization: a user can only access their
   * own record unless they have the manager role.
   *
   * @param id The unique identifier of the person to retrieve.
   * @param auth The authentication details of the current user, used to verify authorization.
   * @return A ResponseEntity containing the person (HTTP 200), HTTP 403 Forbidden if access is
   *     denied, or HTTP 404 Not Found if the person doesn't exist.
   */
  @GetMapping("/{id}")
  public ResponseEntity<Person> getPersonById(@PathVariable Integer id, Authentication auth) {
    try {
      if (!isManager(auth)) {
        Optional<Person> me = currentPerson(auth);
        if (me.isEmpty() || !me.get().getId().equals(id)) {
          return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
      }

      return personRepository
          .findById(id)
          .map(ResponseEntity::ok)
          .orElse(ResponseEntity.notFound().build());

    } catch (Exception e) {
      log.error("GET /api/persons/{} failed", id, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Creates and saves a new person, assigning them a specific role and securely encoding their
   * password before persisting.
   *
   * @param rid The ID of the role to assign to the new person.
   * @param person The Person object containing the details to be saved.
   * @return A ResponseEntity containing the newly created person (HTTP 201 Created), or HTTP 404
   *     Not Found if the role or request body is missing.
   */
  @PostMapping("/roleid/{rid}")
  public ResponseEntity<Person> createPerson(
      @PathVariable Integer rid, @RequestBody(required = false) Person person) {
    try {
      if (person == null) {
        return ResponseEntity.notFound().build();
      }
      Optional<Role> role = roleRepository.findById(rid);
      if (role.isEmpty()) {
        return ResponseEntity.notFound().build();
      }
      person.setRole(role.get());
      person.setPassword(passwordEncoder.encode(person.getPassword()));
      Person saved = personRepository.save(person);
      return ResponseEntity.status(HttpStatus.CREATED).body(saved);

    } catch (Exception e) {
      log.error("POST /api/persons/roleid/{} failed", rid, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Updates an existing person's details, updates their role, and optionally updates and encodes
   * their password if a new one is provided.
   *
   * @param id The ID of the person to be updated.
   * @param rid The ID of the role to assign to the person.
   * @param update The Person object containing the updated fields.
   * @return A ResponseEntity containing the updated person (HTTP 200), or HTTP 404 Not Found if the
   *     person or role cannot be found.
   */
  @PutMapping("/{id}/roleid/{rid}")
  public ResponseEntity<Person> updatePerson(
      @PathVariable Integer id,
      @PathVariable Integer rid,
      @RequestBody(required = false) Person update) {
    try {
      if (update == null) {
        return ResponseEntity.notFound().build();
      }
      Optional<Role> role = roleRepository.findById(rid);
      if (role.isEmpty()) {
        return ResponseEntity.notFound().build();
      }
      Optional<Person> existing = personRepository.findById(id);
      if (existing.isEmpty()) {
        return ResponseEntity.notFound().build();
      }

      Person person = existing.get();
      person.setRole(role.get());
      person.setUsername(update.getUsername());
      person.setFirstname(update.getFirstname());
      person.setLastname(update.getLastname());
      person.setCity(update.getCity());
      person.setDateOfBirth(update.getDateOfBirth());
      if (update.getPassword() != null && !update.getPassword().isBlank()) {
        person.setPassword(passwordEncoder.encode(update.getPassword()));
      }

      return ResponseEntity.ok(personRepository.save(person));

    } catch (Exception e) {
      log.error("PUT /api/persons/{}/roleid/{} failed", id, rid, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Deletes all persons stored in the database.
   *
   * @return A ResponseEntity with an HTTP 204 No Content status upon successful deletion, or HTTP
   *     500 on error.
   */
  @DeleteMapping
  public ResponseEntity<Void> deleteAllPersons() {
    try {
      personRepository.deleteAll();
      return ResponseEntity.noContent().build();
    } catch (Exception e) {
      log.error("DELETE /api/persons failed", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Deletes a specific person from the database based on their ID.
   *
   * @param id The unique identifier of the person to delete.
   * @return A ResponseEntity with an HTTP 204 No Content status upon successful deletion, or HTTP
   *     500 on error.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePerson(@PathVariable Integer id) {
    try {
      personRepository.deleteById(id);
      return ResponseEntity.noContent().build();
    } catch (Exception e) {
      log.error("DELETE /api/persons/{} failed", id, e);
      return ResponseEntity.internalServerError().build();
    }
  }
}
