package cy.ac.ucy.cs.epl425.HRS.controller;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.model.Role;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import cy.ac.ucy.cs.epl425.HRS.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private static final Logger log = LoggerFactory.getLogger(PersonController.class);

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    private boolean isManager(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }

    private Optional<Person> currentPerson(Authentication auth) {
        return personRepository.findByUsername(auth.getName());
    }


    @GetMapping
    public ResponseEntity<List<Person>> getAllPersons(
            @RequestParam(required = false) String city) {
        try {
            List<Person> persons = (city != null && !city.isBlank())? personRepository.findByCityContainingIgnoreCase(city): personRepository.findAll();

            return persons.isEmpty()? ResponseEntity.noContent().build(): ResponseEntity.ok(persons);

        } catch (Exception e) {
            log.error("GET /api/persons failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Person> getPersonById(
            @PathVariable Integer id,
            Authentication auth) {
        try {
            if (!isManager(auth)) {
                Optional<Person> me = currentPerson(auth);
                if (me.isEmpty() || !me.get().getId().equals(id)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
            }

            return personRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());

        } catch (Exception e) {
            log.error("GET /api/persons/{} failed", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @PostMapping("/roleid/{rid}")
    public ResponseEntity<Person> createPerson(
            @PathVariable Integer rid,
            @RequestBody(required = false) Person person) {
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
